package com.placemant_team.agent_system.tool;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;




public class MissingEmailTool {


    private final Path file;

    public MissingEmailTool(Path file) {
        this.file = file;
    }

    public void resetFile() throws IOException {
        Files.writeString(file, "", StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }

    @Tool(description = "Save a company name to the file of companies with no email in valid format. "
            + "A valid email has the form name@domain.extension: one @ sign, at least one character before it, "
            + "and a domain with a dot followed by letters after it, with no spaces. "
            + "Values such as '--', '234', '--323', or 'hr@7span' are not valid. "
            + "Call this once for each company whose email text does not contain a value in that form.")
    public String saveCompanyWithoutEmail(
            @ToolParam(description = "The company name") String companyName) {


        System.out.println("in tool for add in file for /n"+companyName);
        try {
            Files.writeString(file, companyName + System.lineSeparator(),
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            return "Saved " + companyName;
        } catch (IOException e) {
            return "Failed to save " + companyName + ": " + e.getMessage();
        }
    }

}
