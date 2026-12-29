package com.placemant_team.agent_system.controller;


import com.placemant_team.agent_system.compny_db.CompanyService;
import com.placemant_team.agent_system.dto.Company;
import com.placemant_team.agent_system.dto.EmailAndCompny;
import com.placemant_team.agent_system.dto.EmailDto;
import com.placemant_team.agent_system.service.ForXl_Service;
import com.placemant_team.agent_system.service.GmailService;
import com.placemant_team.agent_system.service.Search_Engin;
import org.springframework.ai.chat.client.ChatClient;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.regex.Pattern;


@RestController
public class AppController {

    private final ChatClient chatClient;
    private final Search_Engin search_engin;
    private final GmailService gmailService;
    private final ForXl_Service forXlService;
    private final CompanyService companyService;





    public AppController(ChatClient.Builder builder, Search_Engin searchEngin, GmailService gmailService, ForXl_Service forXlService, CompanyService companyService) {

        this.chatClient = builder.build();
        search_engin = searchEngin;
        this.gmailService = gmailService;
        this.forXlService = forXlService;
        this.companyService = companyService;
    }


//-------------------------------------------------------------------------------------------------------------------------




//@PostMapping(path = "/",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
//    String app(
//            @RequestParam String email,
//               @RequestParam(required = false) String company,
//               @RequestParam(value = "file", required = false) MultipartFile file
//) throws InterruptedException {
//
//    Company emailAndCompny = new Company(email,company);
//         EmailDto redy_tosend_email = gmailService.emailcreater(emailAndCompny);
//        return gmailService.sendEmail(redy_tosend_email,file);
//}






    //-----------------------------------------------------------------------------------------------------------------------------------------------------------
    @PostMapping(value = "/upload", consumes = "multipart/form-data")
    public ResponseEntity<?> uploadCompanies(
            @RequestParam("excel") MultipartFile excelFile,
            @RequestParam("pdf") MultipartFile pdfFile
    ) throws Exception {

        if (excelFile.isEmpty()) {
            return ResponseEntity.badRequest().body("File is empty");
        }

        List<Company> companies = forXlService.readCompanies(excelFile);
        System.out.println("xl sheet is ready to loop");

        for (Company company : companies) {
            EmailAndCompny emailAndCompny = gmailService.extra_thing_remover_for_email(company);
            if (!emailAndCompny.email().isEmpty()) {

            List<String> emaillist = emailAndCompny.email();
            for (String email : emaillist) {

                EmailDto emailDto = gmailService.emailcreater(email, emailAndCompny.compny());
                String send = gmailService.sendEmail(emailDto, pdfFile);

                if (send.equals("email is sent"))
                { companyService.create(emailAndCompny.compny(), email);}



            }

        }
        }
        System.out.println("all job is don---------------------------");
        return  ResponseEntity.ok("all job is don");
    }














}