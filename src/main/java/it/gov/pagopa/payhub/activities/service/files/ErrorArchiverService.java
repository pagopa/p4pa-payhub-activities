package it.gov.pagopa.payhub.activities.service.files;

import it.gov.pagopa.payhub.activities.dto.ErrorFileDTO;
import it.gov.pagopa.payhub.activities.exception.NotRetryableActivityException;
import it.gov.pagopa.payhub.activities.utils.Utilities;
import it.gov.pagopa.pu.processexecutions.dto.generated.IngestionFlowFile;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

/**
 * A base service for archiving error files.
 * This class provides common functionality for writing error data to CSV files and archiving them into ZIP archives.
 * It is designed to be extended by specific error archiver services for different types of error DTOs.
 *
 * @param <T> The type of the error DTO.
 */
@Slf4j
public abstract class ErrorArchiverService<T extends ErrorFileDTO, R> {

    private static final String ERRORFILE_PREFIX = "ERROR-";

    private final Path sharedDirectoryPath;
    private final String errorFolder;
    private final FileArchiverService fileArchiverService;
    private final CsvService csvService;

    protected ErrorArchiverService(
            String sharedFolder,
            String errorFolder,
            FileArchiverService fileArchiverService,
            CsvService csvService
    ) {
        this.sharedDirectoryPath = Path.of(sharedFolder);
        this.errorFolder = errorFolder;
        this.fileArchiverService = fileArchiverService;
        this.csvService = csvService;
    }


    protected abstract List<String[]> getHeaders(R result);

    /**
     * Writes error data into a CSV file.
     *
     * @param workingDirectory  The directory where the file should be created.
     * @param ingestionFlowFile The metadata of the ingestion file.
     * @param errorList         The list of errors to write
     * @param result            The result of ingestion file
     */
    public void writeErrors(Path workingDirectory, IngestionFlowFile ingestionFlowFile, List<T> errorList, R result) {

        if(CollectionUtils.isEmpty(errorList)){
            return;
        }

        List<String[]> data = errorList.stream()
                .map(e -> getCsvRow(e.toCsvRow(), result))
                .toList();

        try {
            String errorFileName = ERRORFILE_PREFIX + Utilities.replaceFileExtension(ingestionFlowFile.getFileName(), ".csv");
            Path errorCsvFilePath = workingDirectory.resolve(errorFileName);

            csvService.createCsv(errorCsvFilePath, getHeaders(result), data);
            log.info("Error CSV created: {}", errorCsvFilePath);

        } catch (IOException e) {
            throw new NotRetryableActivityException(e.getMessage());
        }
    }

    private String[] getCsvRow(String[] row, R result){
        if (result instanceof CsvHeaderAware aware
                && aware.getOriginalHeader() != null
                && row.length < aware.getOriginalHeader().length + 2) {
            String[] rowPadded = new String[aware.getOriginalHeader().length + 2];
            Arrays.fill(rowPadded, "");
            rowPadded[rowPadded.length - 2] = row[row.length - 2];
            rowPadded[rowPadded.length - 1] = row[row.length - 1];
            return rowPadded;
        }
        return row;
    }

    /**
     * Archives an error file to a specified target directory.
     * This method takes an error file and moves it to a target directory for archiving. It constructs
     * the original file path and the target directory path, then invokes the {@link FileArchiverService}
     * to perform the archiving operation.
     *
     * @param workingDirectory     the working directory where to search for error files to be archived. This file is moved from its original location to the target directory.
     * @param ingestionFlowFileDTO the ingestion flow file
     * @return the name of the archived error file (ZIP) if exists
     */
    public String archiveErrorFiles(Path workingDirectory, IngestionFlowFile ingestionFlowFileDTO) {
        try {
            List<Path> errorFiles;
            try (Stream<Path> fileListStream = Files.list(workingDirectory)) {
                errorFiles = fileListStream
                        .filter(f -> f.getFileName().toString().startsWith(ERRORFILE_PREFIX))
                        .toList();
            }

            if (!errorFiles.isEmpty()) {

                Path targetDirectory = sharedDirectoryPath
                        .resolve(String.valueOf(ingestionFlowFileDTO.getOrganizationId()))
                        .resolve(ingestionFlowFileDTO.getFilePathName())
                        .resolve(errorFolder);

                String zipFileName = ERRORFILE_PREFIX + Utilities.replaceFileExtension(ingestionFlowFileDTO.getFileName(), ".zip");
                Path zipFile = workingDirectory.resolve(zipFileName);

                fileArchiverService.compressAndArchive(errorFiles, zipFile, targetDirectory);

                return zipFileName;
            } else {
                return null;
            }
        } catch (IOException e){
            log.error("Something gone wrong while trying to archive error file!", e);
            return null;
        }
    }
}
