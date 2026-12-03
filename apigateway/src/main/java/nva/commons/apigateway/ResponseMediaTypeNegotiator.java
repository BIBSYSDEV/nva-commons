package nva.commons.apigateway;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import nva.commons.apigateway.mediatype.ContentNegotiator;
import nva.commons.apigateway.mediatype.MediaTypeParseResult;
import nva.commons.apigateway.mediatype.MediaTypeParser;

final class ResponseMediaTypeNegotiator {

  private static final String BARE_WILDCARD = "*";
  private static final MediaTypeParser MEDIA_TYPE_PARSER = MediaTypeParser.defaultParser();
  private static final ContentNegotiator CONTENT_NEGOTIATOR = ContentNegotiator.defaultNegotiator();

  private ResponseMediaTypeNegotiator() {}

  static Optional<MediaType> negotiate(
      Optional<String> acceptHeader, Collection<MediaType> candidates) {
    var accept =
        MEDIA_TYPE_PARSER.parseList(
            acceptHeader
                .filter(header -> !BARE_WILDCARD.equals(header.strip()))
                .orElse(MediaType.ANY_TYPE.toString()));
    return isUnparseable(accept) ? Optional.empty() : preferredCandidate(accept, candidates);
  }

  private static boolean isUnparseable(MediaTypeParseResult accept) {
    return accept.mediaTypes().isEmpty() && !accept.isValid();
  }

  private static Optional<MediaType> preferredCandidate(
      MediaTypeParseResult accept, Collection<MediaType> candidates) {
    var candidatesByRepresentation =
        candidates.stream()
            .flatMap(candidate ->
                MEDIA_TYPE_PARSER
                    .parse(candidate.toString())
                    .first()
                    .map(representation -> Map.entry(representation, candidate))
                    .stream())
            .toList();
    var representations = candidatesByRepresentation.stream().map(Map.Entry::getKey).toList();
    return CONTENT_NEGOTIATOR
        .best(accept, representations)
        .flatMap(preferred ->
            candidatesByRepresentation.stream()
                .filter(entry -> entry.getKey().equals(preferred))
                .findFirst())
        .map(Map.Entry::getValue);
  }
}
