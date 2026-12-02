# Advocu Java integration

Use Advocu's read-only API to fetch community member profiles and activities.
The repository includes Java clients for OAuth and the Advocu API, a local
HTTP interface, and an optional MCP server.

## Set up credentials

You need JDK 21 and read-only Advocu OAuth client credentials for your
community. Get the client ID, client secret, and community slug from your
Advocu administrator.

```sh
git clone https://github.com/shelajev/mcp-advocu.git
cd mcp-advocu
./mvnw clean verify
cp .env.example .env
chmod 600 .env
```

Fill in `ADVOCU_CLIENT_ID` and `ADVOCU_CLIENT_SECRET` in the gitignored
`.env`. Set `ADVOCU_COMMUNITY_SLUG` for your community. You can also supply
these settings as environment variables to the server process.

## Use Advocu without MCP

Start the app from the checkout with the MCP transport disabled.

```sh
java -Dquarkus.mcp.server.stdio.enabled=false -jar target/quarkus-app/quarkus-run.jar
```

In another terminal, try the local HTTP endpoints. They bind to
`127.0.0.1:8080` and return cached member and activity data as JSON.

```sh
curl --fail http://127.0.0.1:8080/cache/members
curl --fail http://127.0.0.1:8080/cache/activities
```

For another Quarkus application, start with
[`AdvocuAuthService`](src/main/java/org/acme/AdvocuAuthService.java),
the [REST clients](src/main/java/org/acme/client), and the
[response models](src/main/java/org/acme/model). Use the Advocu settings from
[`application.properties`](src/main/resources/application.properties) and the
Quarkus REST Client Jackson dependency from [`pom.xml`](pom.xml).

Inject `AdvocuAuthService` with `@Inject` and `AdvocuApiClient` with
`@RestClient`. The auth service obtains and caches an OAuth token. Its
`getAccessToken()` method returns the complete Authorization header value.

```java
String community = authService.getCommunitySlug();
String authorization = authService.getAccessToken();
var members = apiClient.getMemberProfiles(community, 0, 100, authorization).getContent();
var activities = apiClient.getActivities(community, null, null, 0, 100, null, authorization).getContent();
```

The direct client calls fetch one page at a time, starting at page 0. The local
HTTP endpoints fetch subsequent pages and cache the results.

## Optional MCP setup

Add a local stdio server to your MCP client. This example works with clients
that accept an `mcpServers` JSON configuration on macOS and Linux. Replace the
last argument with the absolute path to your checkout. The command changes to
that directory so Quarkus can find `.env`. If your client cannot find Java,
replace `java` with the absolute path to the Java 21 executable.

```json
{
  "mcpServers": {
    "advocu": {
      "command": "/bin/sh",
      "args": [
        "-c",
        "cd \"$1\" && exec java -Dquarkus.http.port=0 -jar target/quarkus-app/quarkus-run.jar",
        "advocu",
        "/absolute/path/to/mcp-advocu"
      ]
    }
  }
}
```

On Windows, build with `mvnw.cmd clean verify`. Configure your client to run
`java -Dquarkus.http.port=0 -jar <absolute-path-to-quarkus-run.jar>` over stdio
with the checkout as its working directory, or supply the three settings as
environment variables to the server process.

After connecting, list the server's tools and call `searchCaptains` with a
member name you expect to find.

If OAuth returns `401 invalid_client`, check that the client ID and secret are
a matching pair and are still active. If the tool list fails, check that the
client can find Java and the built JAR.

The tools can return member profile data, including email addresses. Enable
the server only in an MCP client approved to handle your community's data.
