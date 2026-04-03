package com.recvue.portal.web;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Base controller for all REST API endpoints. Enforces the versioning convention so that every API
 * path is under {@code /api/v1/}. Controllers should extend this class and define their resource
 * paths (e.g. {@code @RequestMapping("/users")}); the effective path becomes {@code /api/v1/users}.
 */
@RestController
@RequestMapping("/api/v1")
public abstract class BaseApiController {
  // Subclasses add @RequestMapping for their resource(s), e.g. @RequestMapping("/users")
}
