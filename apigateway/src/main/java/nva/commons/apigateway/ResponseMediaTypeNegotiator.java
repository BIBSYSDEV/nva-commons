package nva.commons.apigateway;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import nva.commons.apigateway.mediatype.ContentNegotiator;
import nva.commons.apigateway.mediatype.MediaTypeParser;

final class ResponseMediaTypeNegotiator {

  private static final MediaTypeParser MEDIA_TYPE_PARSER = MediaTypeParser.defaultParser();
  private static final ContentNegotiator CONTENT_NEGOTIATOR = ContentNegotiator.defaultNegotiator();

  private ResponseMediaTypeNegotiator() {}

  static Optional<MediaType> negotiate(
      Optional<String> acceptHeader, Collection<MediaType> supportedMediaTypes) {
    var accept = MEDIA_TYPE_PARSER.parseList(acceptHeader.orElse(MediaType.ANY_TYPE.toString()));
    var supportedByRepresentation =
        supportedMediaTypes.stream()
            .collect(
                Collectors.toMap(
                    mediaType ->
                        MEDIA_TYPE_PARSER.parse(mediaType.toString()).first().orElseThrow(),
                    Function.identity(),
                    (first, duplicate) -> first,
                    LinkedHashMap::new));
    return CONTENT_NEGOTIATOR
        .best(accept, List.copyOf(supportedByRepresentation.keySet()))
        .map(supportedByRepresentation::get);
  }
}
