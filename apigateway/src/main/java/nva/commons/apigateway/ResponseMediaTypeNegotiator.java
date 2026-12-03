package nva.commons.apigateway;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import nva.commons.apigateway.mediatype.ContentNegotiator;
import nva.commons.apigateway.mediatype.MediaTypeParser;

final class ResponseMediaTypeNegotiator {

  private static final MediaTypeParser MEDIA_TYPE_PARSER = MediaTypeParser.defaultParser();
  private static final ContentNegotiator CONTENT_NEGOTIATOR = ContentNegotiator.defaultNegotiator();

  private ResponseMediaTypeNegotiator() {}

  static Optional<MediaType> negotiate(
      Optional<String> acceptHeader, Collection<MediaType> supportedMediaTypes) {
    var accept = MEDIA_TYPE_PARSER.parseList(acceptHeader.orElse(MediaType.ANY_TYPE.toString()));
    var supported = List.copyOf(supportedMediaTypes);
    var representations =
        supported.stream()
            .map(mediaType -> MEDIA_TYPE_PARSER.parse(mediaType.toString()).first().orElseThrow())
            .toList();
    return CONTENT_NEGOTIATOR
        .best(accept, representations)
        .map(representations::indexOf)
        .map(supported::get);
  }
}
