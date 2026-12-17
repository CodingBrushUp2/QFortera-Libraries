# QFortera Libraries

Open-source security engineering for Java and .NET. First module: **DataGuard**, a default-deny projection of structured operational metadata.

Status: **0.1.0-alpha.1 candidate**, not production-ready or published to package registries. No employer source, production data or commercial-product dependencies. Apache-2.0. Package coordinates are provisional.

## DataGuard

Use trusted application-owned policies to select approved flat fields and validate their values before a specific logging or AI-context boundary. Exact ASCII literals and canonical bounded nonnegative integers only. Unknown or invalid fields are omitted. No runtime dependencies, reflection, LLM, telemetry, network calls or automatic middleware.

### Java (17+)

```java
import com.qfortera.dataguard.DataGuard;
import com.qfortera.dataguard.FieldRule;
import java.util.Map;

var guard = new DataGuard(Map.of(
    "method", FieldRule.oneOf("GET", "POST"),
    "status", FieldRule.integer(100, 599),
    "elapsedMs", FieldRule.integer(0, 600000)));
var safe = guard.project(Map.of(
    "method", "GET", "status", "200", "elapsedMs", "35",
    "authorization", "Bearer synthetic-token"));
// safe: {elapsedMs=35, method=GET, status=200}
```

### C# (.NET 10 recommended; .NET 8 compatibility only)

```csharp
using QFortera.DataGuard;

var guard = new DataGuard(new Dictionary<string, FieldRule>
{
    ["method"] = FieldRule.OneOf("GET", "POST"),
    ["status"] = FieldRule.Integer(100, 599),
    ["elapsedMs"] = FieldRule.Integer(0, 600000)
});
var safe = guard.Project(new Dictionary<string, string?>
{
    ["method"] = "GET", ["status"] = "200", ["elapsedMs"] = "35",
    ["authorization"] = "Bearer synthetic-token"
});
```

Both return read-only maps, not serialized messages. Pass only projected fields to the intended sink via its structured logging or JSON API; never fall back to the original payload after an error. Create policies from trusted application code/configuration, not an incoming request or model output. Use a stable map and avoid collecting sensitive data in the first place.

## Build and validate

From the repository root:

```sh
bash scripts/test-java.sh
mvn -B -f java/dataguard/pom.xml clean verify
dotnet run --project dotnet/QFortera.DataGuard.Smoke -c Release -- contracts/dataguard-v1.tsv
dotnet pack dotnet/QFortera.DataGuard -c Release -o artifacts/nuget
```

Use Java 17/21, Maven 3.9+, and .NET 10 SDK with the .NET 8 targeting pack if building both frameworks. Both languages share the synthetic contract fixtures. Java smoke tests passed on the local candidate; Maven and .NET packaging are pending. .NET 8 is a legacy compatibility target, not a recommended deployment target.

## Distribution

Proposed Maven: `com.qfortera:qfortera-data-guard:0.1.0-alpha.1`. Proposed NuGet: `QFortera.DataGuard` at `0.1.0-alpha.1`. Neither is claimed published. No hosted CI or publishing automation.

## Limits

This is data minimization, not DLP, encryption, prompt-injection defense, authorization, a compliance guarantee, or a full HTTP/JSON sanitizer. A poorly designed policy can still disclose sensitive data; other logging paths are not protected. See [threat model](docs/threat-model.md) and [release gates](docs/release.md).
