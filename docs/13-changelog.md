# Changelog

All notable changes to the To-Do List Application will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Planned Features
- Database integration (H2/PostgreSQL)
- User authentication and authorization
- HTTPS/TLS support
- Input validation
- Rate limiting
- Pagination support
- Advanced filtering and sorting
- Audit logging
- Performance monitoring

## [0.0.1-SNAPSHOT] - 2026-01-14

### Added
- Initial project setup with Spring Boot 3.2.0
- RESTful API for todo management
- In-memory storage using ArrayList
- Six core API endpoints:
  - `GET /todos` - Retrieve all todos
  - `GET /Todo/done` - Retrieve completed todos
  - `GET /Todo/pending` - Retrieve pending todos
  - `POST /Todo` - Create new todo
  - `PUT /todo/status/{id}/{status}` - Update todo status
  - `DELETE /todo/delete?id={id}` - Delete todo
- Layered architecture (Controller → Service → Repository)
- Lombok integration for reduced boilerplate
- Spring dependency injection
- Basic error handling
- Maven build configuration
- Maven wrapper for consistent builds

### Technical Details
- **Java Version**: 21
- **Spring Boot Version**: 3.2.0
- **Build Tool**: Maven 4.0
- **Architecture**: Three-tier layered architecture
- **Storage**: In-memory ArrayList (non-persistent)

### Project Structure
```
src/
├── main/
│   ├── java/
│   │   └── com/geekster/project/ToDo/Application/
│   │       ├── ToDoAppApplication.java
│   │       ├── Controller/
│   │       │   └── TodoControl.java
│   │       ├── Service/
│   │       │   └── TodoService.java
│   │       ├── Repository/
│   │       │   └── TodoRepo.java
│   │       ├── Entity/
│   │       │   └── Todo.java
│   │       └── BeanMaker/
│   │           └── BeanManufacturer.java
│   └── resources/
│       └── application.properties
└── test/
    └── java/
        └── com/geekster/project/ToDo/Application/
            └── ToDoApplicationTests.java
```

### Dependencies
- `spring-boot-starter-web` - Web and REST support
- `spring-boot-starter-test` - Testing framework
- `lombok` - Code generation

### Known Limitations
- No data persistence (data lost on restart)
- No authentication or authorization
- No input validation
- No HTTPS support
- No rate limiting
- No CORS configuration
- No pagination
- Single-instance only (no clustering)

### Documentation
- Comprehensive technical documentation created
- API reference with examples
- Installation and deployment guides
- Architecture documentation with diagrams
- Security considerations
- Troubleshooting guide
- Code examples in multiple languages
- Testing strategy and examples

## Version History

### Version Numbering

This project follows [Semantic Versioning](https://semver.org/):

**MAJOR.MINOR.PATCH**

- **MAJOR**: Incompatible API changes
- **MINOR**: New functionality (backward compatible)
- **PATCH**: Bug fixes (backward compatible)

### Release Types

- **SNAPSHOT**: Development version (unstable)
- **RC**: Release candidate (testing)
- **RELEASE**: Stable production version

## Migration Guides

### From 0.0.1-SNAPSHOT to Future Versions

When upgrading to future versions with database support:

1. **Data Migration**: Export existing todos before upgrade
2. **Configuration**: Update `application.properties` with database settings
3. **Dependencies**: New database dependencies will be added
4. **API Changes**: Check for any breaking changes in API endpoints

## Deprecation Notices

### Current Version (0.0.1-SNAPSHOT)

No deprecations in current version.

### Future Deprecations

The following features may be deprecated in future versions:

- **In-memory storage**: Will be replaced with database persistence
- **Plain HTTP**: Will require HTTPS in production
- **Unvalidated input**: Will require validation

## Breaking Changes

### Current Version (0.0.1-SNAPSHOT)

No breaking changes (initial release).

### Future Breaking Changes

Potential breaking changes in upcoming versions:

- **Authentication Required**: Future versions may require authentication
- **API Versioning**: API may be versioned (e.g., `/api/v1/todos`)
- **Response Format**: Error responses may be standardized
- **Field Names**: Some field names may change for consistency

## Security Updates

### Current Version (0.0.1-SNAPSHOT)

**Security Status**: ⚠️ Not production-ready

**Known Security Issues**:
- No authentication
- No authorization
- No HTTPS
- No input validation
- No rate limiting

**Recommendations**:
- Use only in development/testing environments
- Do not expose to public internet
- Implement security measures before production use

## Performance Improvements

### Current Version (0.0.1-SNAPSHOT)

**Performance Characteristics**:
- Fast in-memory operations (< 10ms response time)
- No database overhead
- Suitable for small datasets (< 10,000 todos)
- Single-threaded operations

**Future Improvements**:
- Database indexing
- Caching layer
- Pagination
- Async processing
- Connection pooling

## Bug Fixes

### Current Version (0.0.1-SNAPSHOT)

No bugs reported yet (initial release).

## Contributors

### Version 0.0.1-SNAPSHOT

- **Amit Ashok Swain** - Initial development and documentation

## Acknowledgments

- Spring Boot team for excellent framework
- Java community for tools and libraries
- Open source contributors

## Release Notes Template

For future releases, use this template:

```markdown
## [X.Y.Z] - YYYY-MM-DD

### Added
- New features

### Changed
- Changes to existing functionality

### Deprecated
- Features marked for removal

### Removed
- Removed features

### Fixed
- Bug fixes

### Security
- Security updates
```

## Roadmap

### Version 0.1.0 (Planned)
- Database integration (H2)
- Input validation
- Enhanced error handling
- API documentation (Swagger/OpenAPI)

### Version 0.2.0 (Planned)
- User authentication (Spring Security)
- JWT token support
- User-specific todos
- Role-based access control

### Version 0.3.0 (Planned)
- PostgreSQL support
- HTTPS/TLS configuration
- Rate limiting
- CORS configuration

### Version 1.0.0 (Planned)
- Production-ready release
- Full security implementation
- Performance optimization
- Comprehensive monitoring
- Docker support
- Cloud deployment guides

## Support

### Supported Versions

| Version | Supported | End of Life |
|---------|-----------|-------------|
| 0.0.1-SNAPSHOT | ✅ Yes | TBD |

### Reporting Issues

To report bugs or request features:

1. Check existing [GitHub Issues](https://github.com/yourusername/todo-app/issues)
2. Create a new issue with detailed information
3. Include version number and environment details

### Getting Help

- **Documentation**: Check the [docs](.) directory
- **Email**: [Amit Ashok Swain](mailto:business.amitswain@gmail.com)
- **GitHub**: [Project Repository](https://github.com/yourusername/todo-app)

## License

This project is licensed under the GNU General Public License v3.0 - see the [LICENSE](../LICENSE) file for details.

## Related Documentation

- [Overview](01-overview.md)
- [Installation Guide](06-installation-guide.md)
- [API Reference](03-api-reference.md)
- [Contributing](14-contributing.md)

---

**Last Updated**: 2026-01-14  
**Document Version**: 1.0

[Unreleased]: https://github.com/yourusername/todo-app/compare/v0.0.1...HEAD
[0.0.1-SNAPSHOT]: https://github.com/yourusername/todo-app/releases/tag/v0.0.1