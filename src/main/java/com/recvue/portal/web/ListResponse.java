package com.recvue.portal.web;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;

/**
 * Standard envelope for list responses. Single-item responses return the object at the top level;
 * list responses use this envelope with {@code data} and {@code meta}.
 *
 * <p>Field names are camelCase, lowercase start, no special characters.
 */
public record ListResponse<T>(List<T> data, Meta meta) {

  public static <T> ListResponse<T> of(List<T> data, int page, int size) {
    return new ListResponse<>(data, new Meta(size, page));
  }

  /** Pagination/list metadata. */
  @JsonInclude(JsonInclude.Include.NON_EMPTY)
  public record Meta(int size, int page) {}
}
