package com.crawler.manager;

import com.crawler.manager.structures.Patch;
import com.google.api.client.http.HttpRequestInitializer;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.drive.Drive;
import com.google.api.services.drive.DriveScopes;
import com.google.api.services.drive.model.File;
import com.google.auth.http.HttpCredentialsAdapter;
import com.google.auth.oauth2.ServiceAccountCredentials;
import org.apache.commons.io.IOUtils;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Unmarshaller;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeoutException;

/**
 * Manage patch repository on Google Drive and crawler.jar in local
 */
public class Repository {
    // ****************************
    // Constant
    // ****************************

    /**
     * Operating filename
     */
    private static final String OPERATING_FILE = "crawler.jar";
    /**
     * Use for get data
     */
    private static final JsonFactory JSON_FACTORY = GsonFactory.getDefaultInstance();
    /**
     * Credentials file path
     */
    private static final String CREDENTIALS_FILE_PATH = "/com/crawler/manager/monolist.json";
    /**
     * Service account email
     */
    private static final String SERVICE_ACCOUNT = "drive-viewer@monolist-371408.iam.gserviceaccount.com";
    /**
     * App name
     */
    private static final String APPLICATION_NAME = "Monolist";
    /**
     * Scopes
     */
    private static final List<String> SCOPES = List.of(DriveScopes.DRIVE_READONLY);
    /**
     * Folder ID
     */
    private static final String FOLDER_ID = "'1p1Nh-n7d2e6yqd5BeqMFt4yH7gA_PHJi'";
    /**
     * Archived Folder ID
     */
    private static final String ARCHIVED_FOLDER_ID = "'1d3ydl7idipFPY74iXgEeZQVA6IMEnuLf'";

    // ****************************
    // Properties
    // ****************************

    /**
     * XML unmarshaller
     */
    Unmarshaller unmarshaller;

    /**
     * HTTP Client
     */
    private Drive drive;

    /**
     * Constructor
     */
    public Repository() throws Exception {
        // Create some transport
        final NetHttpTransport HTTP_TRANSPORT = new NetHttpTransport.Builder().build();
        // Get credential as resource
        InputStream resourceAsStream = App.class.getResourceAsStream(CREDENTIALS_FILE_PATH);
        // Create request initializer
        HttpRequestInitializer requestInitializer = new HttpCredentialsAdapter(ServiceAccountCredentials.fromStream(resourceAsStream).createScoped(SCOPES).createDelegated(SERVICE_ACCOUNT));

        // Create drive instance
        drive = new Drive.Builder(HTTP_TRANSPORT, JSON_FACTORY, createInterceptedRequestInitializer(requestInitializer)).setApplicationName(APPLICATION_NAME).build();

        // Create JAXBContext
        JAXBContext jc = JAXBContext.newInstance(Patch.class);
        // Create Marshaller
        unmarshaller = jc.createUnmarshaller();
    }

    // ****************************
    // Public
    // ****************************

    /**
     * Get the name of file where patch should be applied to
     *
     * @return
     */
    public static String getLocalOperatingFile() {
        return OPERATING_FILE;
    }

    /**
     * Get all Monolist patches from Drive
     *
     * @return
     */
    public ArrayList<Patch> getPatches() throws TimeoutException {
        // Create output holder
        ArrayList<Patch> patches = new ArrayList<>();
        // Create Array to hold all file on Drive
        ArrayList<File> files = new ArrayList<>();

        try {
            // Get active patch's file
            files.addAll(getPatchesFromID(FOLDER_ID));
            // Get archived patch's file
            files.addAll(getPatchesFromID(ARCHIVED_FOLDER_ID));

            // Iterate through each file
            for (File file : files) {
                // Extract patch info from file
                patches.add(extractPatch(file));
            }
        } catch (IOException e) {
            e.printStackTrace();
            throw new TimeoutException();
        }

        return patches;
    }

    /**
     * Install patch to local machine
     *
     * @param driveID
     */
    public void installPatch(String driveID) throws TimeoutException {
        // Create Path of origin operating file
        Path originPath = Paths.get(Helper.getCurrentDirectory(), getLocalOperatingFile());
        // Create Path of temp operating file
        Path tempPath = Paths.get(Helper.getCurrentDirectory(), getLocalOperatingFile() + ".temp");

        // Get file and download
        try {
            // Check if Path exist
            if (!Files.exists(tempPath)) {
                // If not, create the damn file
                Files.createFile(tempPath);
            }

            // Create a FileOutputStream point to the temp operating file (overwrite mode)
            FileOutputStream fos = new FileOutputStream(tempPath.toFile(), false);
            // Download file from Google Drive and write to FileOutputStream
            drive.files().get(driveID).executeMediaAndDownloadTo(fos);

            // Close resources
            fos.close();

            // Attempt to overwrite the origin operating file with temp operating file
            Files.move(tempPath, originPath, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            // Attempt to delete temp file
            try {
                Files.deleteIfExists(tempPath);
            } catch (IOException e1) {
                e1.printStackTrace();
            }

            e.printStackTrace();
            throw new TimeoutException();
        }
    }

    // ****************************
    // Private
    // ****************************

    /**
     * This is an obnoxious way to intercept with HttpRequest
     * Initialize method direct mutate HttpRequest object rather than itself
     * So we can just use another requestInitializer (1) in another requestInitializer (2)
     * But, HttpRequest will receive data from requestInitializer that pass it into initialize method
     *
     * @param requestInitializer
     * @return
     */
    private HttpRequestInitializer createInterceptedRequestInitializer(HttpRequestInitializer requestInitializer) {
        return httpRequest -> {
            requestInitializer.initialize(httpRequest);

            // Timeout will be 2 minute
            httpRequest.setConnectTimeout(2 * 60000);
            httpRequest.setReadTimeout(2 * 60000);
        };
    }

    /**
     * Get all patches in folder id
     *
     * @param driveID
     * @return
     */
    private List<File> getPatchesFromID(String driveID) throws IOException {
        // Create query
        String query = driveID  + " in parents" +
                " and not trashed" +
                " and not explicitlyTrashed" +
                " and name != 'Archive'";

        return drive.files().list().setQ(query).setFields("files(id, name)").setOrderBy("name desc").execute().getFiles();
    }

    /**
     * Extract patch in each version folder
     *
     * @param patchRepo
     * @return
     */
    private Patch extractPatch(File patchRepo) throws IOException, TimeoutException {
        // Create holder
        Patch patch = new Patch();
        // Create query
        String query = "'" + patchRepo.getId() + "' in parents" +
                " and not trashed" +
                " and not explicitlyTrashed";

        // Get file list (include 1. crawler.jar and 2. info.xml)
        List<File> fileList = drive.files().list().setQ(query).setFields("files(id, name)").setOrderBy("name").execute().getFiles();

        try {
            // Unmarshall XML string to Patch
            for (File file : fileList) {
                if (file.getName().equals("info.xml")) {
                    // Unmarshall the patch
                    patch = (Patch) unmarshaller.unmarshal(new StringReader(getContent(file)));
                    // Break the loop
                    break;
                }
            }

            // Set patch address
            patch.setAddress("https://drive.google.com/drive/folders/" + patchRepo.getId());
            // Check if patch is not archived
            if (!patch.isDeprecated()) {
                // Set Patch id
                patch.setId(fileList.get(0).getId());
            }
        } catch (JAXBException e) {
            e.printStackTrace();
        }

        return patch;
    }

    /**
     * Get content of file
     *
     * @param file
     * @return
     * @throws TimeoutException
     */
    private String getContent(File file) throws TimeoutException {
        // Create output holder
        String content = "";

        if (file == null) {
            return content;
        }

        // Try to open InputStreamReader of media's input stream
        try (InputStreamReader is = new InputStreamReader(drive.files().get(file.getId()).executeMediaAsInputStream())) {
            content = IOUtils.toString(is);
        } catch (IOException e) {
            e.printStackTrace();
            throw new TimeoutException();
        }

        return content;
    }
}
