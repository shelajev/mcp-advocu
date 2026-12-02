# Advocu MCP server

Query Advocu community members and activities from an MCP client. The server
can search members by name, email or ID, filter members by country, and look up
recent activities or filter them by keyword or member.

## Set up the server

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

## Connect your MCP client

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
member name you expect to find. A tool list confirms the MCP connection. A
successful search confirms access to Advocu.

If OAuth returns `401 invalid_client`, check that the client ID and secret are
a matching pair and are still active. If the tool list fails, check that the
client can find Java and the built JAR.

The tools can return member profile data, including email addresses. Enable
the server only in an MCP client approved to handle your community's data.
