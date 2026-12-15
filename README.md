# DevConnect · Spring Boot Lab 01

**Deepak Kushwaha** · 25BCS10083 · 2029 Group C

The API manages developer profiles and projects. Projects have one owner and can have multiple members.

## Run locally

Use JDK 17 or newer and make sure `JAVA_HOME` points to that JDK. From the repository root, run `.\mvnw.cmd spring-boot:run` on Windows or `./mvnw spring-boot:run` on macOS or Linux. The API runs at `http://localhost:8080`. Check `GET /health` after startup.

The default H2 database is stored under `data/` and keeps records when the app restarts. To use PostgreSQL, create a database owned by your local application user and set these environment variables before starting the app.

| Variable | Local PostgreSQL example |
| --- | --- |
| `DEVCONNECT_DB_URL` | `jdbc:postgresql://localhost:5432/devconnect` |
| `DEVCONNECT_DB_USERNAME` | Your database user |
| `DEVCONNECT_DB_PASSWORD` | Your database password |

Hibernate updates the schema at startup. Maven's test suite uses an isolated in-memory database. Run it with `.\mvnw.cmd test` or `./mvnw test`.

## Endpoints

The base paths are `/api/v1/developers` and `/api/v1/projects`. Send JSON with `Content-Type: application/json` for POST, PUT and PATCH.

| Method | Path relative to the base path | Result |
| --- | --- | --- |
| POST | Base path | `201` and the created record |
| GET | Base path | `200` and the list |
| GET | `/{id}` | `200` and the matching record |
| PUT | `/{id}` | `200` and the fully updated record |
| PATCH | `/{id}` | `200` and the partially updated record |
| GET | `/search?skill=Java` | `200` and a list of case-insensitive exact skill matches |
| GET | `/developer/{developerId}` (projects only) | `200` and the projects the developer owns or has joined |

List and search requests return `[]` when there are no matches. Unknown records, project owners and members return `404`. Invalid field values return `400`. An email address or phone number already in use returns `409`.

### Developer fields

POST and PUT require `name`, `email`, `phoneNumber`, `bio` and `yearsOfExperience` (0–60). Optional fields are `city`, `skills` (an array of skill names), `githubUrl` and `linkedInUrl`. Email addresses are stored in lowercase and checked for duplicates without regard to case.

Responses include these fields plus `id`, `createdAt` and `updatedAt`. The server assigns the ID and timestamps. `updatedAt` starts as `null`.

```json
{
  "name": "Asha Rao",
  "email": "asha@example.com",
  "phoneNumber": "+91-9000000001",
  "bio": "I build Java APIs.",
  "city": "Bengaluru",
  "skills": ["Java", "SQL"],
  "yearsOfExperience": 1.5
}
```

### Project fields

POST and PUT require `projectTitle`, `projectDescription` and `projectOwnerId`. Optional fields are `skills` (an array of skill names), `gitHubUrl` and `memberIds` (an array of developer IDs). Owner and member IDs must refer to existing developers. Repeated member IDs are stored once.

Responses include these fields plus the server-generated `projectId` and `projectCreatedAt`. The owner and members appear as IDs.

```json
{
  "projectTitle": "Study Planner",
  "projectDescription": "Tracks study sessions and assignments.",
  "projectOwnerId": 1,
  "skills": ["Java"],
  "memberIds": [2]
}
```

### PUT and PATCH

PUT replaces all writable fields. Omitted optional text fields become `null` and omitted lists become empty. PATCH leaves omitted fields and explicit `null` values unchanged. A list in a PATCH replaces the whole list. Send `[]` to clear it. Both methods preserve each record's ID and creation timestamp.

## API request checklist

Use the sample JSON above and substitute the IDs returned by your own API.

1. POST two developers with distinct emails and phone numbers. For the second one, change the example's name, email and phone. Save the returned IDs. GET the developer list and each developer by ID.
2. POST a project using the first developer as owner and the second one as member. GET the project list and the new project by ID. Check that the response contains IDs for its owner and members.
3. PUT the first developer with a changed name and the other required fields. PUT the project with a changed title and all required fields. Check that the IDs and creation timestamps match the POST responses.
4. PATCH the first developer with `{"city":"Pune","bio":null}` and the project with `{"projectDescription":"Adds reminders","gitHubUrl":null}`. GET both records and check that only the supplied non-null fields changed, along with the developer's update timestamp.
5. Search both modules for a saved skill in a different case, then search for an unused skill and expect `[]`. Query projects by each developer ID and confirm one result per project.
6. Check `404` for unknown developer and project IDs. Try a duplicate email or phone number and expect `409`. Try to PATCH a project with an unknown owner or member ID and confirm a subsequent GET returns the previous project data.
7. PATCH the project with `{"memberIds":[]}`. The former member should stop seeing that project in their project lookup. The owner should still see it.
8. Stop and restart the app with the same database configuration. GET the records again and verify the changes survived.

## Verification performed

The Maven build and Spring Boot context test passed on Java 17. File-backed H2 and PostgreSQL 18 each passed 46 live HTTP checks across both modules. The checks covered DTO response fields, duplicate contacts, missing records, owner and member lookups, and persistence after restarting the app.
