# Media Module

The **Media Module** (`com.sashia.ecommerce.media`) provides digital asset management, physical storage, and generic
polymorphic attachment for the e-commerce modular monolith.

Unlike standard business modules that only persist relational database records, the media module bridges database
persistence with physical disk file I/O, binary content streaming, and polymorphic attachment to business entities (such
as products, services, or categories).

---

## Architecture Overview

```
com.sashia.ecommerce.media/
├── package-info.java                          # @NamedInterface("media") - Public API boundary
├── Media.java                                 # JPA Entity (media.media table)
├── MediaService.java                          # Public API interface for consumers
├── MediaProperties.java                       # Configuration properties (sashia.media.*)
├── MediaResourceType.java                     # Polymorphic target enum (PRODUCT, SERVICE, etc.)
├── MediaStatus.java                           # Media status enum (SAVED, DRAFT)
├── README.md                                  # Module documentation
├── dto/
│   ├── package-info.java                      # @NamedInterface("dto")
│   ├── MediaContent.java                      # Binary Resource + HTTP headers value object
│   ├── MediaResponse.java                     # Public media metadata response record
│   ├── MediaUploadRequest.java                # Multipart upload request record
│   ├── MediaUpdateRequest.java                # Metadata update request record
│   ├── MediaSearchRequest.java                # Search and filter query record
│   ├── MediaSyncRequest.java                  # Explicit resource synchronization DTO
│   └── MediaTypeCode.java                     # Type code enum (IMAGE, VIDEO, AUDIO, etc.)
└── internal/                                  # Module private implementation
    ├── MediaController.java                   # Package-private REST endpoints (/media/**)
    ├── MediaServiceImpl.java                  # Business logic & storage coordination
    ├── MediaRepository.java                   # Spring Data JPA Repository + Specifications
    ├── MediaMapper.java                       # Entity <-> DTO & Content translations
    ├── MediaSpecification.java                # Dynamic Spring Data JPA Specifications
    ├── MediaStorage.java                      # Storage SPI abstraction
    └── LocalMediaStorage.java                 # Local disk storage implementation
```

---

## Core Domain Concepts

### 1. Polymorphic Resource Attachment

Media assets are attached polymorphically to domain entities using composite discriminator columns:

- `resourceType`: Enum representing the owner entity type (`PRODUCT`, `SERVICE`, `CATEGORY`, `USER`, etc.).
- `resourceId`: The primary key ID of the owning entity.

This eliminates hard database foreign keys between `media` and caller modules, preserving clean module boundaries and
independent lifecycles.

### 2. Physical File Storage & Integrity

- **Storage SPI (`MediaStorage`)**: Decouples domain logic from physical storage mechanisms.
- **`LocalMediaStorage`**: Implements local filesystem storage with path traversal protection, hashed sub-pathing, and
  unique slug naming.
- **Rollback Cleanup**: Files uploaded within transactions that subsequently roll back or fail are cleanly purged to
  prevent orphan files on disk.

---

## Public API & DTOs

### Requests & Value Objects

- **`MediaUploadRequest`**: Multi-file upload carrying `MultipartFile[] files`, `MediaResourceType resourceType`, and
  `resourceId`.
- **`MediaUpdateRequest`**: Modifies media metadata (`displayOrder`, `isCover`, `altText`).
- **`MediaSearchRequest`**: Search filters (`resourceType`, `resourceId`, `status`, `type`).
- **`MediaSyncRequest`**: Reconciles and synchronizes the active list of media IDs associated with a specific resource.
- **`MediaContent`**: Wraps the binary Spring `Resource`, media type, file size, and slug for streaming.

### Response

- **`MediaResponse`**: Returns `id`, `slug`, `url`, `type`, `resourceType`, `resourceId`, `size`, `isCover`,
  `displayOrder`, `altText`, and audit timestamps.

---

## REST Endpoints (`/media`)

All endpoints are package-private within `internal.MediaController`.

| Method   | Path                                           | Security                         | Description                                                                        |
|----------|------------------------------------------------|----------------------------------|------------------------------------------------------------------------------------|
| `GET`    | `/media/files/{slug:.+}`                       | `permitAll()`                    | Streams binary content with caching headers, ETag support, and nosniff protection. |
| `POST`   | `/media/upload`                                | `hasAuthority('CREATE_MEDIA')`   | Multipart file upload endpoint.                                                    |
| `GET`    | `/media/{id}`                                  | `permitAll()`                    | Retrieves media metadata by ID.                                                    |
| `GET`    | `/media/resources/{resourceType}/{resourceId}` | `permitAll()`                    | Lists all media attached to a specific resource.                                   |
| `GET`    | `/media`                                       | `hasAuthority('READ_ALL_MEDIA')` | Paginated search of media records with filters.                                    |
| `PUT`    | `/media/{id}`                                  | `hasAuthority('UPDATE_MEDIA')`   | Updates media metadata.                                                            |
| `PUT`    | `/media/sync`                                  | `hasAuthority('UPDATE_MEDIA')`   | Synchronizes media IDs for a given resource.                                       |
| `DELETE` | `/media/{id}`                                  | `hasAuthority('DELETE_MEDIA')`   | Deletes media record and physical file from disk.                                  |

---

## Usage in Consuming Modules

Example: Synchronizing product gallery images in `ProductServiceImpl`:

```java
// Inject MediaService into your feature service
private final MediaService mediaService;

@Override
@Transactional
public Long create(ProductCreateRequest request) {
    Product product = productRepository.save(ProductMapper.toEntity(request));

    if (request.mediaIds() != null && !request.mediaIds().isEmpty()) {
        mediaService.sync(MediaResourceType.PRODUCT, product.getId(), request.mediaIds());
    }

    return product.getId();
}

@Override
@Transactional
public void delete(Long id) {
    productRepository.deleteById(id);
    mediaService.deleteByResource(MediaResourceType.PRODUCT, id);
}
```

---

## Security Authorities

| Authority        | Scope                                                               |
|------------------|---------------------------------------------------------------------|
| `permitAll()`    | Downloading files (`/media/files/{slug}`) & querying resource media |
| `CREATE_MEDIA`   | Uploading new media assets (`POST /media/upload`)                   |
| `UPDATE_MEDIA`   | Updating metadata and synchronizing resource media sets             |
| `DELETE_MEDIA`   | Deleting media assets                                               |
| `READ_ALL_MEDIA` | Administrative query across all media records                       |
