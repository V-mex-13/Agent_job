package com.placemant_team.agent_system.service;

import com.placemant_team.agent_system.dto.Company;
import com.placemant_team.agent_system.dto.EmailAndCompny;
import com.placemant_team.agent_system.dto.EmailDto;
import com.placemant_team.agent_system.promt.Promt;
import com.placemant_team.agent_system.tool.MissingEmailTool;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.checkerframework.checker.nullness.qual.MonotonicNonNull;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.regex.Pattern;

@Service
public class GmailService {

    private final JavaMailSender mailSender;
    private final String fromAddress;
    private  final ChatClient chatClient;
    private  final Promt promt;
    private final MissingEmailTool missingEmailTool;

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");





    public GmailService(JavaMailSender mailSender,
                        @Value("${spring.mail.username}") String fromAddress,
                        ChatClient.Builder chatClient, Promt promt,
                        MissingEmailTool missingEmailTool
                        ) {
        this.mailSender = mailSender;
        this.fromAddress = fromAddress;
        this.chatClient = chatClient.build();
        this.promt = promt;
        this.missingEmailTool = missingEmailTool;
    }



    //    who send email

    public String sendEmail(EmailDto emailDto, MultipartFile file) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, file != null, "UTF-8");

            helper.setFrom(fromAddress);
            helper.setTo(emailDto.to());
            helper.setSubject(emailDto.subject());
            helper.setText(emailDto.body());

            if (file != null && !file.isEmpty()) {
                helper.addAttachment(file.getOriginalFilename(), file);
            }
            System.out.println("email is sendig----------------------");
               mailSender.send(message);
            return "email is sent";
        } catch (MessagingException e) {
            throw new RuntimeException(e);
        }
    }



//who creat email
public EmailDto emailcreater(String email,String compny) throws InterruptedException {



        String emailandcompny = email + compny;
        Thread.sleep(10_000);
    System.out.println("email creating ------------");

          return chatClient
                .prompt()
                .system(promt.EMAIL_WRITER_SYSTEM_PROMPT)
                .user(emailandcompny)
                .call()
                .entity(EmailDto.class);

}


//who remove extra part if have
    public   EmailAndCompny extra_thing_remover_for_email(@RequestBody Company data) throws InterruptedException {

        System.out.println(" chaking email-------"+ data.email());

        Thread.sleep(10_000);// 6 seconds between requests = 10 per minute


        return chatClient
                .prompt()
                .system(promt.CLEANER_SYSTEM_PROMPT)
                .user(data.toString())
                .tools(missingEmailTool)
                .call()
                .entity(EmailAndCompny.class);


    }
//    ----------------------------------------------------------------------------
}