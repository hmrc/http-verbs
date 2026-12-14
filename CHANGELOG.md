# Changelog

## 15.9.0

### Dependency upgrades

| Dependency | From | To |
|---|---:|---:|
| SBT | 1.10.10 | 1.13.2 |
| Scala 2.13 | 2.13.16 | 2.13.18 |
| Scala 3 | 3.3.6 | 3.3.9 |
| mdc | 0.4.0 | 0.5.0 |
| config | 1.4.3 | 1.4.10 |
| core | 1.7.16 | 1.8.2 |
| izumi-reflect | 2.3.8 | 3.0.11 |
| play-json | 3.0.5 | 3.0.6 |
| slf4j-api | 2.0.9 | 2.0.20 |
| play-ahc-ws | 3.0.9 | 3.0.12 |
| | **Test-only dependencies**
| scalatest | 3.2.17 | 3.2.20 |
| scalacheck-1-17 | 3.2.17.0 | scalacheck-1-18 3.2.19.0 |
| mockito-4-11 | 3.2.17.0 | mockito 5-23 3.2.20.0 |
|
| play-test | 3.0.9 | 3.0.12 |
| logback-classic | 1.4.11 | 1.6.8 |
| wiremock | 3.0.0-beta-7 | wiremock-standalone 4.0.0-beta.44 |
| slf4j-simple | 2.0.7 | 2.0.20 |

### Possible compatibility issues

- **wiremock**: switched from `wiremock` to `wiremock-standalone`. The standalone artifact bundles its dependencies, reducing the risk of dependency conflicts with the application's classpath, particularly Jackson version conflicts.
- **Scala 2.13.18**: Services and libraries on Scala 2.13 need `scalaVersion` 2.13.18 or later.

### Version 15.8.0

- HttpClientV2 now suppresses HTML in error response body

### Version 15.7.0
 
- Version of MDC bumped to 0.4.0

### Version 15.6.0

- Removes support for Play 2.9

### Version 15.5.0

- Update sttp.model dependency

### Version 15.4.0

- Query parameters are now passed on to HttpHooks when using the original `HttpClient`.
- Version of MDC bumped to 0.2.0

### Version 15.2.0

Drops support for Play 2.8

### Version 15.0.0

- Built for Scala 3 in addition to 2.13.
- Scala 2.12 has been dropped.
- `HttpClient` has been deprecated in favour of `HttpClientV2`
- Some old deprecations relating to `UpstreamErrorResponse` and `HttpResponse` have been removed.

### Version 14.12.0

Adds support for Play 3.0

### Version 14.11.0

Adds support for Play 2.9

### Version 14.8.0

Fixes case-insensitivity of `HttpResponse#headers` for Scala 2.13

### Version 14.0.0

Improves hook-data model for auditing.

This should not affect most clients, as long as a compatible library versions are used. It is generally expected that clients only depend on `bootstrap-play` which will transitively provide compatible versions.


## Version 13.13.0

### Adds HttpClientV2
This is in addition to `HttpClient` (for now), so can be optionally used instead.

See [README](/README.md) for details.

### WSProxyConfiguration

`WSProxyConfiguration.apply` has been deprecated, use `WSProxyConfiguration.buildWsProxyServer` instead.

There are some differences with `WSProxyConfiguration.buildWsProxyServer`:
  * configPrefix is fixed to `proxy`.
  * `proxy.proxyRequiredForThisEnvironment` has been replaced with `http-verbs.proxy.enabled`, but note, it defaults to `false` (rather than `true`). This is appropriate for local development and tests, but will need enabling when deployed (if not already enabled by environmental configuration).


## Version 13.12.0

### Supported Play Versions

Drops support for Play 2.6 and Play 2.7. Only Play 2.8 is supported.

## Version 13.0.0

| Change | Complexity | Fix  |
|--------------------------------------------------------------|------------|-----------------------------------------------|
| Headers no longer automatically forwarded to external hosts  | **Major**  | Team decision required on individual services |
| HeaderCarrierConverter method changes                        | Medium     | [Scalafix available](https://github.com/hmrc/scalafix-rules/blob/master/http-verbs-13/rules/src/main/scala/fix/HeaderCarrier.scala) |
| Configuration no longer optional on some traits              | Medium     | [Scalafix available](https://github.com/hmrc/scalafix-rules/blob/master/http-verbs-13/rules/src/main/scala/fix/OptionalConfig.scala) |
| HeaderNames package change                                   | Minor      | [Scalafix available](https://github.com/hmrc/scalafix-rules/blob/master/http-verbs-13/rules/src/main/scala/fix/HttpVerbs13RenamePackages.scala) |
| URLs can now be supplied as `java.net.URL`                   | Minor      | Optional change |
| Removed deprecated values from `SessionKeys`                 | Minor      | Use auth client retrievals |
| All sent request headers explicitly passed to HttpHook       | Minor      | Distinction between sent headers and HeaderCarrier is useful|
| Transport layer explicitly passed all headers (e.g doPost)   | Minor      | All headers can be obtained from HeaderCarrier.headersForUrl |

To run a scalafix rule on your project, please refer to [the usage docs](https://github.com/hmrc/scalafix-rules#usage).

### Headers no longer automatically forwarded to external hosts
Explicit headers (those modelled explicitly in the `HeaderCarrier`) are no longer automatically forwarded to external hosts. **This is a potentially breaking change, dependent on the actions of a particular microservice.** We expect a majority of services to see no impact with this change.

Our services rely on common headers sent between microservices, but these are not required externally. Sending certain headers to external hosts has security implications.

To provide a header from the HeaderCarrier to an external party, the header should be provided explicitly via the *VERB* methods (GET, POST etc.).
You can look them up from the headerCarrier by name. E.g. to forward Authorization and X-Request-Id header (case insensitive):
```scala
client.GET("https://externalhost/api", headers = hc.headers("Authorization", "X-Request-Id"))
```

#### Internal hosts

There is no change in which headers are forwarded to internal hosts.

The hosts identified as internal is configured by `internalServiceHostPatterns` and now includes `localhost` as default. Platform application configuration will provide all required defaults.

Please see the [README](README.md#propagation-of-headers) for more details about usage.

### HeaderCarrierConverter method changes
HeaderCarrierConverter has moved package, and consolidated and simplified the available methods.

`HeaderCarrierConverter.fromHeadersAndSession` and `HeaderCarrierConverter.fromHeadersAndSessionAndRequest` are deprecated. The methods replacing them are `HeaderCarrierConverter.fromRequest` and `HeaderCarrierConverter.fromRequestAndSession` instead, which have less parameter permutations, and easier to discover and document.

Please see the [README](README.md#creating-headercarrier) for example usage.

A scalafix for this specific change is available to run.

### HeaderNames package change
The Headers `Authorization`, `ForwardedFor`, `RequestChain`, `RequestId`, `SessionId` have been moved from package `uk.gov.hmrc.http.logging` to `uk.gov.hmrc.http`.

We believe this was a piece of technical debt, from when these cases classes lived in a different project.

A scalafix for this specific change is available to run.

### Configuration no longer optional on some traits
`configuration` as required by some traits (`WSRequestBuilder` and `Retries`) has changed from `Option[com.typesafe.config.Config]` to `com.typesafe.config.Config`.

This change makes it easier to reason about default behaviour, both for developers, and for automated tooling. Prior to this change, the defaults were split between configuration files and fallback `getOrElse` methods in code.

If you don't want to provide any specific configuration (e.g. testing), then change `configuration = None` to `configuration = com.typesafe.config.ConfigFactory.load()`.

A scalafix for this specific change is available to run.

### URLs can now be supplied as `java.net.URL`

Providing URLs as Strings encourages using string concatenation to build URLs, which may cause unintended issues with escaping. Internally, all Strings parameters are converted to URLs, but exposing this in the API provides earlier feedback that usage may be wrong. String is still supported.

Please see the [README](README.md#urls) for more information.

### Removed deprecated values from `SessionKeys`

The deprecated values (since 2016) `SessionKeys.name`, `SessionKeys.email`, `SessionKeys.agentName`, and `SessionKeys.affinityGroup` have been deleted. [Auth client retrievals](https://github.com/hmrc/auth-client/blob/master/src/main/scala/uk/gov/hmrc/auth/core/retrieve/v2/Retrievals.scala) should be used instead.

## Version 12.0.0

### SessionKeys
The fields `authProvider` ('ap'), `userId` and `token` are no longer available in the session and these names have been removed from SessionKeys object.

### HeaderCarrier
The fields `token` and `userId` are no longer available in the session and so have been removed from HeaderCarrier

### Configuration
The configuration key `httpHeadersWhitelist` has been replaced with `bootstrap.http.headersAllowlist`. `httpHeadersWhitelist` will no longer take effect.

## Version 11.0.0

### HttpReads

The default implicits for `HttpReads` have been deprecated. There are new implicits, which need to be pulled in explicitly with
```scala
import uk.gov.hmrc.http.HttpReads.Implicits._
```
The behaviour of the predefined implicits are not quite the same as the deprecated ones, and you are encouraged to define your own HttpReads if none are appropriate. The differences are:
* You will have to explicitly state the type of the response - it will not resolve to `HttpResponse` if none is specified. (i.e. `GET(url)` will now be `GET[HttpResponse](url)`). It is deemed better to be explicit since the type will dictate how errors are handled.
* The default `HttpRead[HttpResponse]` will no longer throw an exception if there is a non-2xx status code. Since the HttpResponse already encodes errors, it expects you will handle this yourself. To get the behaviour similar to previous (see Exceptions for differences), use:
```scala
implicit val legacyRawReads: HttpReads[HttpResponse] =
  HttpReads.Implicits.throwOnFailure(HttpReads.Implicits.readEitherOf(HttpReads.Implicits.readRaw))
```
* `HttpReads[Option[A]]` only returns None for 404, and will try to parse other responses. Previously, 204 was also treated as None, consider representing this with Unit instead.
* The `HttpReads[A]` where `A` is defined by a `play.api.libs.json.Reads[A]` works in the same way as before, i.e. throws exceptions for non-2xx response codes (`UpstreamErrorResponse`), and json parsing errors (`JsValidationException`). Since the http-verbs API operates within `Future`, this is probably the simplest response type, since Future offers recovery, and if not handled, will propagate to the caller. However the HttpReads can be combined with other HttpReads to return the errors in different ways. E.g.
    * `HttpReads[Either[UpstreamErrorResponse, JsResult[A]]]`
    * `HttpReads[Try[JsResult[A]]]`,
      These error encoded types are available for any response type not just json

### HttpResponse

The trait for HttpResponse will be replaced with a case class. You should only create instances with the `HttpResponse.apply` function, and not extend it.
If your clients previously relied on an instance of `WSHttpResponse` being returned, they will have to change to use the `HttpResponse` abstraction.

### Exceptions

The new `HttpReads` instances only return `UpstreamErrorResponse` for failures returned from upstream services. They will no longer return `HttpException` which will be reserved for problems in making the request (e.g. `GatewayTimeoutException` for timeout exceptions and `BadGatewayException` for connect exceptions), and originate in the service itself.
The trait `UpstreamErrorResponse` will be replaced with a case class, and the subclasses `Upstream4xxResponse` and `Upstream5xxResponse` have been deprecated in preparation. If you need to pattern match on these types, use `UpstreamErrorResponse.Upstream4xxResponse` and `UpstreamErrorResponse.Upstream5xxResponse` instead.
