package com.example.HighVolumeIngestionService.IngestionService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.Getter;
import org.apache.commons.fileupload2.core.FileItemInput;
import org.apache.commons.fileupload2.jakarta.JakartaServletFileUpload;
import org.apache.commons.io.IOUtils;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

@Component
public class Parser {

    /**
     * Parses a Multipart request and streams the file directly to the service.
     * Returns a ResponseEntity indicating success or failure.
     */

    private InputStreaming inputStreaming;
    //Constructor injection
    public Parser(InputStreaming inputStreaming){
        this.inputStreaming=inputStreaming;
    }

    public void fileParser(HttpServletRequest request) throws IOException, RuntimeException {

        // 1. Safety Check: Is this actually a file upload request?
        // Note: We use 'request' here, not 'file' (renamed parameter for clarity)
        if (!JakartaServletFileUpload.isMultipartContent(request)) {
            throw new IOException("Request is not multipart");
        }

        // 2. Create the Handler
        JakartaServletFileUpload upload = new JakartaServletFileUpload();

        try {
            // 3. Get the Stream Iterator (The "Live Pipe")
            var iter = upload.getItemIterator(request);

            // 4. Loop through the parts (Form fields vs Files)
            while (iter.hasNext()) {
                FileItemInput item = iter.next();
                String name = item.getFieldName();
                InputStream stream = item.getInputStream();

                if (item.isFormField()) {
                    // Read simple form fields (e.g., text inputs)
                    // We must read the stream here to advance the iterator,
                    // otherwise the parser might get stuck.
                    String value = IOUtils.toString(stream, StandardCharsets.UTF_8);
                    System.out.println("Form Field '" + name + "' detected: " + value);
                } else {
                    // It's the File! (Binary stream)
                    System.out.println("File Field '" + name + "' detected.");

                    // -------------------------------------------------------
                    // INTEGRATION POINT: Pass the RAW stream to your service
                    // -------------------------------------------------------
                    // This blocks until the entire stream is read by the service.
                    inputStreaming.inputStreaming(stream);
                }
            }
        } catch (Exception e) {
            // Handle network interruptions or parsing errors
            System.err.println("--------------------------------------------------------");
            System.err.println("Streaming failed: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Runtime Error at Parser.java");
        }
    }
}