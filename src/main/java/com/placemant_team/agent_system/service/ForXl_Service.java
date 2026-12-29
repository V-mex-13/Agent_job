package com.placemant_team.agent_system.service;


import com.placemant_team.agent_system.dto.Company;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@Service
public class ForXl_Service {



    public List<Company> readCompanies(MultipartFile file) throws Exception {
        List<Company> companies = new ArrayList<>();
        Workbook workbook = WorkbookFactory.create(file.getInputStream());
        DataFormatter formatter = new DataFormatter();

        for (Row row : workbook.getSheetAt(0)) {
            if (row.getRowNum() == 0) continue;

            String name = formatter.formatCellValue(row.getCell(1)).trim();
            String email = formatter.formatCellValue(row.getCell(2)).trim();




                companies.add(new Company(name, email.equals("--") ? "" : email));

        }

        workbook.close();
        return companies;
    }




}
