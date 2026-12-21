package it.gov.pagopa.payhub.activities.service.files;

import it.gov.pagopa.payhub.activities.utils.AESUtils;
import it.gov.pagopa.payhub.activities.utils.FileShareUtils;
import it.gov.pagopa.pu.processexecutions.dto.generated.IngestionFlowFile;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Supplier;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static java.nio.file.StandardCopyOption.REPLACE_EXISTING;
import static java.nio.file.StandardOpenOption.CREATE;
import static java.nio.file.StandardOpenOption.TRUNCATE_EXISTING;

/**
 * Service class responsible for handling archiving ingestion files,
 * including zipping and ecryption files.
 */
@Lazy
@Service
public class FileArchiverService {

    private final Path sharedDirectoryPath;
    private final String archiveFolder;
    /**
     * The password used for encrypting files.
     */
    private final String dataCipherPsw;

    private final ZipFileService zipFileService;

    public FileArchiverService(
            @Value("${folders.shared}") String sharedFolder,
            @Value("${folders.process-target-sub-folders.archive}") String archiveFolder,
            @Value("${cipher.file-encrypt-psw}") String dataCipherPsw,

            ZipFileService zipFileService
    ) {
        this.sharedDirectoryPath = Path.of(sharedFolder);
        this.archiveFolder = archiveFolder;
        this.dataCipherPsw = dataCipherPsw;
        this.zipFileService = zipFileService;

        if (!Files.exists(sharedDirectoryPath)) {
            throw new IllegalStateException("Shared folder doesn't exist: " + sharedDirectoryPath);
        }
    }

    public ZipOutputStream createZipOutputStream(Path zipFilePath) throws IOException {
        Files.createDirectories(zipFilePath.getParent());
        return new ZipOutputStream(Files.newOutputStream(zipFilePath, CREATE, TRUNCATE_EXISTING));
    }

    /**
     * Adds a single file to the already opened zip and deletes the temporary file
     * only after the file has been successfully written into the zip.
     *
     * @param zipOutputStream the opened zip output stream
     * @param fileToAdd       the temporary file to add to the zip
     * @param zipEntryName    the name of the file inside the zip
     */
    public void addToZip(ZipOutputStream zipOutputStream, Path fileToAdd, String zipEntryName) throws IOException {
        if (!Files.isRegularFile(fileToAdd)) {
            return;
        }

        ZipEntry zipEntry = new ZipEntry(zipEntryName);
        zipEntry.setTime(Files.getLastModifiedTime(fileToAdd).toMillis());

        zipOutputStream.putNextEntry(zipEntry);

        try (InputStream inputStream = Files.newInputStream(fileToAdd)) {
            inputStream.transferTo(zipOutputStream);
        } finally {
            zipOutputStream.closeEntry();
        }

        Files.deleteIfExists(fileToAdd);
    }

    public Long encryptAndArchiveZip(Path zipFilePath, Path targetPath) throws IOException {
        File zipped = zipFilePath.toFile();
        Long zippedFileSize = zipped.length();

        cipherAndArchive(zipped, targetPath);

        return zippedFileSize;
    }

    public void compressAndArchive(Path errorFilePath, Path targetDirectory) throws IOException {
        Path tmpZipFilePath = errorFilePath
                .getParent()
                .resolve(errorFilePath.getFileName()+".zip");
        compressAndArchive(List.of(errorFilePath), tmpZipFilePath, targetDirectory);
    }

    /**
     * Compresses the specified list of files into a single archive, encrypts the resulting file, and
     * moves it to the target directory. Original and intermediate files created during the process are cleaned up.
     *
     * @param files2Archive the list of files to be compressed and encrypted.
     * @param file2Zip      the path of the temporary output file used for compression.
     * @param targetPath    the destination path where the encrypted archive will be saved.
     * @throws IOException if an error occurs during compression, encryption, file copying, or cleanup.
     */
    public Long compressAndArchive(List<Path> files2Archive, Path file2Zip, Path targetPath) throws IOException {
        File zipped = zipFileService.zipper(file2Zip, files2Archive);
        Long zippedFileSize = zipped.length();

        cipherAndArchive(zipped, targetPath);

        for (Path path : files2Archive) {
            Files.deleteIfExists(path);
        }

        return zippedFileSize;
    }

    /**
     * Compresses files progressively into a single archive using a supplier.
     * The supplier is called multiple times until it returns null.
     *
     * @param file2ArchiveSupplier supplier of files to be added to the zip.
     * @param file2Zip             the temporary zip file path.
     * @param targetPath           the destination archive folder.
     * @return the size of the generated zip file.
     * @throws IOException if an error occurs during zip creation, encryption, archive or cleanup.
     */
    public Long compressAndArchive(Supplier<Path> file2ArchiveSupplier, Path file2Zip, Path targetPath) throws IOException {
        int archivedFiles = 0;

        try (ZipOutputStream zipOutputStream = createZipOutputStream(file2Zip)) {
            Path nextFile2Archive;

            while ((nextFile2Archive = file2ArchiveSupplier.get()) != null) {
                addToZip(zipOutputStream, nextFile2Archive, nextFile2Archive.getFileName().toString());
                archivedFiles++;
            }
        }

        if (archivedFiles == 0) {
            Files.deleteIfExists(file2Zip);
            return 0L;
        }

        Long zippedFileSize = Files.size(file2Zip);

        cipherAndArchive(file2Zip.toFile(), targetPath);

        return zippedFileSize;
    }

    private void cipherAndArchive(File plainFile, Path targetPath) throws IOException {
        File encrypted = AESUtils.encrypt(dataCipherPsw, plainFile);
        Files.deleteIfExists(plainFile.toPath());
        archive(List.of(encrypted.toPath()), targetPath);
    }

    /**
     * Archives the file specified in the given {@link IngestionFlowFile}. The file is moved to
     * the archive directory located within the same file path.
     *
     * @param ingestionFlowFileDTO the DTO containing details of the file to be archived.
     */
    public void archive(IngestionFlowFile ingestionFlowFileDTO) {
        Path originalFileFolder = FileShareUtils.buildOrganizationBasePath(sharedDirectoryPath,ingestionFlowFileDTO.getOrganizationId())
                .resolve(ingestionFlowFileDTO.getFilePathName());

        Path originalFilePath = originalFileFolder
                .resolve(ingestionFlowFileDTO.getFileName() + AESUtils.CIPHER_EXTENSION);

        Path targetDirectory = originalFileFolder.resolve(archiveFolder);

        archive(List.of(originalFilePath), targetDirectory);
    }

    /**
     * Moves the specified list of files to the target directory and removes the original files after the move.
     * Creates the target directory if it does not exist.
     *
     * @param files2Archive the list of files to move to the target directory.
     * @param targetPath    the directory where the files will be moved.
     */
    public void archive(List<Path> files2Archive, Path targetPath) {
        try {
            Files.createDirectories(targetPath);
            for (Path file : files2Archive) {
                Files.copy(file, targetPath.resolve(file.getFileName()), REPLACE_EXISTING);
                Files.deleteIfExists(file);
            }
        } catch (IOException e){
            throw new IllegalStateException("Cannot archive files: " + files2Archive + " into destination: " + targetPath, e);
        }
    }
}
