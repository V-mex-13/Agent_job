# Agent System (Placement AI Agent)

An AI-assisted job-application mailer built with Spring Boot. You upload an Excel sheet of companies and a PDF resume. The app uses Google Gemini to pull a valid recruiter email out of each row, writes a personalised application email from a fixed template, sends it through Gmail SMTP with the PDF attached, and records each sent address in MySQL. Companies with no usable email are saved to a text file so you can follow up manually.

## Tech Stack

| Area | Technology |
| --- | --- |
| Language | Java 17 |
| Framework | Spring Boot 4.2.0 (Spring MVC, Spring Data JPA, Spring Mail) |
| AI | Spring AI 2.1.0, `spring-ai-starter-model-google-genai` (Google Gemini) |
| Database | MySQL (`mysql-connector-j`) |
| Excel parsing | Apache POI 5.2.5 (`poi-ooxml`) |
| Email | Gmail SMTP via JavaMail (`spring-boot-starter-mail`) |
| Build | Maven (with `mvnw` wrapper) |
| Dev tools | IntelliJ IDEA project files (`.idea/`) |

## Project Structure

```
src/main/java/com/placemant_team/agent_system/
├── AgentSystemApplication.java   # Spring Boot entry point
├── controller/AppController.java # POST /upload — main workflow
├── service/
│   ├── ForXl_Service.java        # Reads the Excel file into Company objects
│   ├── GmailService.java         # AI email cleaning, AI email writing, sending
│   └── Search_Engin.java         # Tavily web search helper (not wired into the flow)
├── promt/Promt.java              # System prompts for the AI (writer and cleaner)
├── tool/MissingEmailTool.java    # AI tool: saves companies that have no valid email
├── compny_db/
│   ├── Company_Entity.java       # JPA entity: id, companyName, email, completedAt
│   ├── CompanyRepository.java    # Spring Data repository
│   └── CompanyService.java       # Save / query / delete logic
├── dto/                          # Company, EmailAndCompny, EmailDto (records)
└── config/AppConfig.java         # Currently empty
src/main/resources/application.properties
```

## How It Works

1. **Upload.** Send a `multipart/form-data` POST to `/upload` with two files: `excel` (the company list) and `pdf` (your resume).
2. **Read.** `ForXl_Service` reads the first sheet. Row 1 is treated as a header and skipped. Column B is the company name and column C is the email text. A value of `--` is treated as empty.
3. **Clean.** For each company, `GmailService` asks Gemini (using `Promt.CLEANER_SYSTEM_PROMPT`) to extract a valid email address from messy text such as `252.career@wpwebinfotech.com fjdfnd`. If no valid email exists, the AI calls `MissingEmailTool`, which appends the company name to `missing-emails.txt`.
4. **Write.** For each valid email, Gemini (using `Promt.EMAIL_WRITER_SYSTEM_PROMPT`) writes the application email from the template.
5. **Send.** `sendEmail` sends the message through Gmail SMTP with the uploaded PDF attached.
6. **Record.** After a successful send, the company and address are saved to the `company_entity` table. The app rejects a duplicate address.
7. A `"all job is don"` response means the loop finished.

## Prerequisites

- JDK 17 or newer
- Maven 3.9+ (or use the included `./mvnw`)
- MySQL 8 running on `localhost:3306`
- A Google Gemini API key
- A Gmail account with an **App Password** (2-Step Verification must be on)
- Optional: a Tavily API key if you use `Search_Engin`

## Configuration

Edit `src/main/resources/application.properties`. Keep real secrets out of this file. Use environment variables instead:

```properties
spring.application.name=agent-system
server.port=8081

# Google Gemini
spring.ai.google.genai.api-key=${GEMINI_API_KEY}
spring.ai.google.genai.chat.options.model=gemini-3.5-flash-lite
gemini.fallback.model=gemini-2.5-flash-lite

# Gmail SMTP
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=${GMAIL_USERNAME}
spring.mail.password=${GMAIL_APP_PASSWORD}
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true

# MySQL
spring.datasource.url=jdbc:mysql://localhost:3306/companydb?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# JPA
spring.jpa.hibernate.ddl-auto=update
```

Set the variables before running:

```bash
export GEMINI_API_KEY=your_key
export GMAIL_USERNAME=you@gmail.com
export GMAIL_APP_PASSWORD=your_app_password
export DB_USERNAME=root
export DB_PASSWORD=your_db_password
export TAVILY_API_KEY=your_tavily_key   # optional
```

## Running the App

```bash
./mvnw spring-boot:run
# or
./mvnw clean package && java -jar target/agent-system-0.0.1-SNAPSHOT.jar
```

The server starts on `http://localhost:8081`.

## Using the API

### `POST /upload`

Form fields:

| Field | Type | Description |
| --- | --- | --- |
| `excel` | file (`.xlsx`) | Company list. Column B = company name, column C = email text. Row 1 is a header. |
| `pdf` | file (`.pdf`) | Resume attached to every email. |

Example with curl:

```bash
curl -X POST http://localhost:8081/upload \
  -F "excel=@companies.xlsx" \
  -F "pdf=@resume.pdf"
```

Response: `all job is don` when processing finishes.

### Excel input example

| (A) | (B) Company | (C) Email text |
| --- | --- | --- |
| 1 | WPWeb Infotech | 252.career@wpwebinfotech.com |
| 2 | TatvaSoft | -- |
| 3 | Uplers | 253.hr@uplers.com John 25 |

Companies without a valid email (such as TatvaSoft above) are written to `missing-emails.txt`.

## Customising the Email

Edit the template in `promt/Promt.java`. It contains the subject, body, and signature, and the sender's name and phone number are hard-coded there. Change these before you use the app. Rule 6 of the prompt tells the model not to leave placeholders in the output.

## Database

Table `company_entity` (created automatically by Hibernate):

| Column | Type | Notes |
| --- | --- | --- |
| `id` | BIGINT | Auto-increment primary key |
| `company_name` | VARCHAR | Company name |
| `email` | VARCHAR | Address the email was sent to |
| `completed_at` | DATETIME | Set by `updateompleted(id)` |

## Known Issues

These are problems I found while reading the code. Check them before running.

1. **The app may not start.** `GmailService` needs a `MissingEmailTool` bean, but the class is not annotated with `@Component`, and `config/AppConfig.java` is empty. Fix: add `@Component` to `MissingEmailTool`, or define it as a `@Bean` in `AppConfig`.
2. **Email output parsing.** The writer prompt asks for plain text starting with `To:` and `Subject:`. `GmailService.emailcreater` calls `.entity(EmailDto.class)`, which expects JSON. This will probably fail. Either ask the model for JSON, or parse the plain text yourself.
3. **Duplicate email aborts the run.** `CompanyService.create` throws if the address already exists. The controller does not catch that, so one duplicate stops the whole upload.
4. **Secrets are in the repository.** The original `application.properties` contains a plaintext Gemini key, a Gmail password, and a MySQL password. Revoke and rotate all of them, and use environment variables as shown above.
5. **Slow by design.** `Thread.sleep(10_000)` runs before each cleaning call and each email write. This keeps you under the Gemini rate limit but makes large lists very slow.
6. **`Search_Engin` is unused.** The Tavily search and the `getHtmlByName` helper are not called anywhere in the flow.
7. **Stray code.** The controller has a commented-out `/` endpoint, and `MissingEmailTool.resetFile()` is never called. You may want to call it at the start of each run so `missing-emails.txt` does not keep old entries.

## Possible Improvements

- Return a per-company report (sent, skipped, failed) instead of one message.
- Add a `@Scheduled` or queue-based sender to respect Gmail daily limits.
- Write unit tests for `ForXl_Service` and the email regex.

## License

No license file is included. Add one before publishing or sharing the project.
