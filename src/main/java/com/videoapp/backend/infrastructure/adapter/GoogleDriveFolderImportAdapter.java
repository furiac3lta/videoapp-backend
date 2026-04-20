package com.videoapp.backend.infrastructure.adapter;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.auth.oauth2.AccessToken;
import com.google.auth.oauth2.GoogleCredentials;
import com.videoapp.backend.domain.exception.DomainException;
import com.videoapp.backend.domain.model.DriveFolderContent;
import com.videoapp.backend.domain.model.DriveVideoFile;
import com.videoapp.backend.domain.port.DriveFolderImportPort;
import com.videoapp.backend.infrastructure.config.GoogleDriveProperties;
import com.videoapp.backend.infrastructure.security.GoogleDriveTokenStore;
import com.videoapp.backend.infrastructure.util.GoogleDriveFolderHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Component
public class GoogleDriveFolderImportAdapter implements DriveFolderImportPort {

    private static final String DRIVE_SCOPE = "https://www.googleapis.com/auth/drive.readonly";
    private static final String DRIVE_ENDPOINT = "https://www.googleapis.com/drive/v3/files";
    private static final Logger log = LoggerFactory.getLogger(GoogleDriveFolderImportAdapter.class);

    private final GoogleDriveProperties properties;
    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final GoogleDriveTokenStore googleDriveTokenStore;

    public GoogleDriveFolderImportAdapter(
            GoogleDriveProperties properties,
            RestClient restClient,
            ObjectMapper objectMapper,
            GoogleDriveTokenStore googleDriveTokenStore
    ) {
        this.properties = properties;
        this.restClient = restClient;
        this.objectMapper = objectMapper;
        this.googleDriveTokenStore = googleDriveTokenStore;
    }

    @Override
    public List<DriveVideoFile> listVideosFromFolder(String folderUrl, String requesterEmail) {
        return getFolderContent(folderUrl, requesterEmail).files();
    }

    @Override
    public DriveFolderContent getFolderContent(String folderUrl, String requesterEmail) {
        String folderId = GoogleDriveFolderHelper.extractFolderId(folderUrl)
                .orElseThrow(() -> new DomainException("Google Drive folder URL is invalid or unsupported"));

        String accessToken = getAccessToken(requesterEmail);
        String folderName = getFolderName(folderId, accessToken);
        List<DriveVideoFile> files = new ArrayList<>();
        String nextPageToken = null;

        do {
            String query = "'" + folderId + "' in parents and trashed=false";
            UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(DRIVE_ENDPOINT)
                    .queryParam("pageSize", 1000)
                    .queryParam("supportsAllDrives", true)
                    .queryParam("includeItemsFromAllDrives", true)
                    .queryParam("fields", "nextPageToken,files(id,name,mimeType,thumbnailLink,webViewLink)");

            if (nextPageToken != null && !nextPageToken.isBlank()) {
                builder.queryParam("pageToken", nextPageToken);
            }

            String uri = builder.encode().toUriString()
                    + "&q=" + URLEncoder.encode(query, StandardCharsets.UTF_8).replace("+", "%20");
            String body = getFromDrive(uri, accessToken);

            try {
                JsonNode root = objectMapper.readTree(body);
                nextPageToken = root.path("nextPageToken").asText(null);
                for (JsonNode fileNode : root.path("files")) {
                    String mimeType = fileNode.path("mimeType").asText("");
                    if (!mimeType.startsWith("video/")) {
                        continue;
                    }

                    String fileId = fileNode.path("id").asText();
                    files.add(new DriveVideoFile(
                            fileId,
                            fileNode.path("name").asText(),
                            "https://drive.google.com/file/d/" + fileId + "/view",
                            fileNode.path("thumbnailLink").asText(""),
                            mimeType
                    ));
                }
            } catch (IOException exception) {
                throw new DomainException("Unable to parse Google Drive response");
            }
        } while (nextPageToken != null && !nextPageToken.isBlank());

        files.sort(Comparator.comparing(DriveVideoFile::name, this::compareNaturally));
        return new DriveFolderContent(folderId, folderName, files);
    }

    private int compareNaturally(String left, String right) {
        List<String> leftParts = splitNatural(left);
        List<String> rightParts = splitNatural(right);
        int max = Math.max(leftParts.size(), rightParts.size());

        for (int index = 0; index < max; index++) {
            if (index >= leftParts.size()) {
                return -1;
            }
            if (index >= rightParts.size()) {
                return 1;
            }

            String leftPart = leftParts.get(index);
            String rightPart = rightParts.get(index);
            boolean leftNumeric = leftPart.chars().allMatch(Character::isDigit);
            boolean rightNumeric = rightPart.chars().allMatch(Character::isDigit);

            int comparison;
            if (leftNumeric && rightNumeric) {
                comparison = Integer.compare(Integer.parseInt(leftPart), Integer.parseInt(rightPart));
            } else {
                comparison = leftPart.compareToIgnoreCase(rightPart);
            }

            if (comparison != 0) {
                return comparison;
            }
        }

        return 0;
    }

    private List<String> splitNatural(String value) {
        List<String> parts = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean currentNumeric = false;

        for (char character : value.toCharArray()) {
            boolean numeric = Character.isDigit(character);
            if (current.isEmpty()) {
                current.append(character);
                currentNumeric = numeric;
                continue;
            }

            if (numeric == currentNumeric) {
                current.append(character);
                continue;
            }

            parts.add(current.toString());
            current = new StringBuilder().append(character);
            currentNumeric = numeric;
        }

        if (!current.isEmpty()) {
            parts.add(current.toString());
        }

        return parts;
    }

    private String getAccessToken(String requesterEmail) {
        return googleDriveTokenStore.findValidToken(requesterEmail)
                .orElseGet(this::getServiceAccountAccessToken);
    }

    private String getServiceAccountAccessToken() {
        if (!properties.enabled() || properties.credentialsPath() == null || properties.credentialsPath().isBlank()) {
            throw new DomainException("No hay permiso activo para leer Google Drive. Salí, volvé a ingresar con Google y aceptá el permiso de Drive.");
        }

        try (InputStream inputStream = new FileInputStream(properties.credentialsPath())) {
            GoogleCredentials credentials = GoogleCredentials.fromStream(inputStream)
                    .createScoped(List.of(DRIVE_SCOPE));
            credentials.refreshIfExpired();
            AccessToken accessToken = credentials.getAccessToken();
            if (accessToken == null) {
                credentials.refresh();
                accessToken = credentials.getAccessToken();
            }
            if (accessToken == null) {
                throw new DomainException("Unable to obtain Google Drive access token");
            }
            return accessToken.getTokenValue();
        } catch (IOException exception) {
            throw new DomainException("Unable to read Google Drive credentials file");
        }
    }

    private String getFolderName(String folderId, String accessToken) {
        String uri = UriComponentsBuilder.fromUriString(DRIVE_ENDPOINT + "/" + folderId)
                .queryParam("supportsAllDrives", true)
                .queryParam("fields", "id,name")
                .encode()
                .toUriString();
        String body = getFromDrive(uri, accessToken);

        try {
            JsonNode root = objectMapper.readTree(body);
            String folderName = root.path("name").asText("");
            if (folderName.isBlank()) {
                throw new DomainException("No se pudo obtener el nombre de la carpeta de Google Drive");
            }
            return folderName;
        } catch (IOException exception) {
            throw new DomainException("No se pudo leer la respuesta de Google Drive para la carpeta");
        }
    }

    private String getFromDrive(String uri, String accessToken) {
        try {
            return restClient.get()
                    .uri(URI.create(uri))
                    .header("Authorization", "Bearer " + accessToken)
                    .retrieve()
                    .body(String.class);
        } catch (RestClientResponseException exception) {
            int status = exception.getStatusCode().value();
            String responseBody = exception.getResponseBodyAsString();
            log.warn("Google Drive API error status={} uri={} body={}", status, uri, responseBody);

            if (status == 400 && responseBody != null
                    && responseBody.toLowerCase().contains("\"location\": \"q\"")) {
                throw new DomainException("Google Drive rechazó la búsqueda dentro de esa carpeta. Revisá que la URL sea una carpeta válida y esté accesible con tu cuenta.");
            }

            if (status == 401) {
                throw new DomainException("Tu permiso de Google Drive venció o no incluye acceso a Drive. Salí y volvé a ingresar con Google.");
            }

            if (status == 403 || status == 404) {
                throw new DomainException("Tu cuenta de Google no tiene permiso para leer esa carpeta, la carpeta no existe o Google Drive API no está habilitada");
            }

            if (status == 400 && responseBody != null && responseBody.toLowerCase().contains("access_not_configured")) {
                throw new DomainException("Google Drive API no está habilitada en tu proyecto de Google Cloud");
            }

            if (status == 400 && responseBody != null && responseBody.toLowerCase().contains("invalid_grant")) {
                throw new DomainException("Google invalidó el permiso de Drive. Salí y volvé a ingresar con Google.");
            }

            throw new DomainException("Google Drive devolvió un error " + status + ". Revisá el permiso sobre la carpeta y la configuración de Google Cloud.");
        }
    }
}
