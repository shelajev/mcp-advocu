# MCP Server for Advocu API Integration

This project implements an MCP (Model-Controller-Presenter) server that integrates with the Advocu API to provide tools for querying information about captains (members) and content (activities).

## Features

The MCP server provides the following tools:

1. **Count Captains**: Count the total number of captains in the community
2. **Filter Captains by Country**: Filter captains by country and get their details
3. **Filter Captains by Company**: Filter captains by company name and get their details
4. **Search Content**: Search for content (activities) by query, providing details like date, title, link, etc.

## Configuration

The application requires the following configuration parameters:

- `ADVOCU_CLIENT_ID`: Client ID for OAuth authentication with Advocu API
- `ADVOCU_CLIENT_SECRET`: Client secret for OAuth authentication with Advocu API
- `ADVOCU_COMMUNITY_SLUG`: Community slug for Advocu API requests

These parameters can be configured in the following ways:

1. **Environment Variables**:
   ```
   export ADVOCU_CLIENT_ID=your-client-id
   export ADVOCU_CLIENT_SECRET=your-client-secret
   export ADVOCU_COMMUNITY_SLUG=your-community-slug
   ```

2. **Application Properties**:
   Edit `src/main/resources/application.properties` and set:
   ```
   advocu.client-id=your-client-id
   advocu.client-secret=your-client-secret
   advocu.community-slug=your-community-slug
   ```

## Running the Application

### Development Mode

You can run the application in dev mode that enables live coding using:

```shell script
./mvnw quarkus:dev
```

> **_NOTE:_**  Quarkus ships with a Dev UI, which is available in dev mode only at <http://localhost:8080/q/dev/>.

### Production Mode

The application can be packaged using:

```shell script
./mvnw package
```

It produces the `quarkus-run.jar` file in the `target/quarkus-app/` directory.
The application is runnable using `java -jar target/quarkus-app/quarkus-run.jar`.

For an _über-jar_, execute:

```shell script
./mvnw package -Dquarkus.package.jar.type=uber-jar
```

### Native Executable

You can create a native executable using:

```shell script
./mvnw package -Dnative
```

Or, if you don't have GraalVM installed, you can run the native executable build in a container:

```shell script
./mvnw package -Dnative -Dquarkus.native.container-build=true
```

## API Documentation

The MCP server exposes the tools through a REST API. You can access the API documentation through the Swagger UI at <http://localhost:8080/q/swagger-ui/> when running in dev mode.

## Implementation Details

For detailed information about the implementation, please refer to the [PLAN.md](PLAN.md) file, which outlines the architecture, components, and implementation details of the Advocu API integration.

## Advocu API

This project integrates with the Advocu API, which provides access to community data including member profiles and activities. The API uses OAuth 2.0 with Client Credentials flow for authentication.

For more information about the Advocu API, please refer to the Advocu API documentation provided by the Advocu team.
