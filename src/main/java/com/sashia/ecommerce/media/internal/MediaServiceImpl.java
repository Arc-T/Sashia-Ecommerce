package com.sashia.ecommerce.media.internal;

import com.sashia.ecommerce.media.Media;
import com.sashia.ecommerce.media.MediaProperties;
import com.sashia.ecommerce.media.MediaResourceType;
import com.sashia.ecommerce.media.MediaService;
import com.sashia.ecommerce.media.MediaStatus;
import com.sashia.ecommerce.media.dto.*;
import com.sashia.shared.exception.InvalidResourceException;
import com.sashia.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MediaServiceImpl implements MediaService {

    private final MediaStorage storage;
    private final MediaProperties properties;
    private final MediaRepository mediaRepository;

    @Override
    @Transactional
    public List<MediaResponse> upload(MediaUploadRequest request) {
        MultipartFile[] files = request.files();

        if (files == null || files.length == 0)
            throw new InvalidResourceException("media.files.required");

        if (files.length > properties.maxFilesPerRequest())
            throw new InvalidResourceException("media.files.too.many");

        if ((request.resourceType() == null) != (request.resourceId() == null))
            throw new InvalidResourceException("media.resource.invalid");

        List<Media> createdMedia = new ArrayList<>(files.length);

        for (int i = 0; i < files.length; i++) {
            MultipartFile file = files[i];
            if (file == null || file.isEmpty())
                throw new InvalidResourceException("media.file.empty");
            if (file.getSize() > properties.maxFileSize().toBytes())
                throw new InvalidResourceException("media.file.too.large");

            String originalName = sanitizeName(file.getOriginalFilename());
            String extension = extractExtension(originalName);
            String mimeType = file.getContentType();
            if (mimeType == null || mimeType.isBlank())
                mimeType = "application/octet-stream";

            String slug = UUID.randomUUID() + (extension.isEmpty() ? "" : "." + extension);
            String key = generateStorageKey(slug);

            String checksum;
            try (InputStream rawIn = file.getInputStream()) {
                MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
                DigestInputStream digestStream = new DigestInputStream(rawIn, sha256);
                storage.store(key, digestStream);
                checksum = HexFormat.of().formatHex(sha256.digest());
            } catch (IOException e) {
                throw new UncheckedIOException("MEDIA_STORE_FAILED", e);
            } catch (NoSuchAlgorithmException e) {
                throw new IllegalStateException("SHA-256 not available", e);
            }

            createdMedia.add(
                    MediaMapper.toEntity(
                            slug,
                            key,
                            originalName,
                            file.getSize(),
                            checksum,
                            mimeType,
                            extension,
                            request,
                            i
                    )
            );
        }

        return mediaRepository.saveAll(createdMedia).stream()
                .map(MediaMapper::toDTO)
                .toList();
    }

    @Override
    public Page<MediaResponse> readAll(Pageable pageable, MediaSearchRequest search) {
        return mediaRepository.findAll(MediaSpecification.bySearch(search), pageable).map(MediaMapper::toDTO);
    }

    @Override
    public Optional<MediaResponse> read(Long id) {
        return mediaRepository.findById(id).map(MediaMapper::toDTO);
    }

    @Override
    public List<MediaResponse> readByResource(MediaResourceType resourceType, Long resourceId) {
        return mediaRepository
                .findAllByResourceTypeAndResourceIdOrderByDisplayOrderAscIdAsc(resourceType, resourceId)
                .stream().map(MediaMapper::toDTO).toList();
    }

    @Override
    public Map<Long, List<MediaResponse>> readByResourceIds(MediaResourceType resourceType, Collection<Long> resourceIds) {
        if (resourceIds == null || resourceIds.isEmpty())
            return Map.of();

        Map<Long, List<MediaResponse>> grouped = new LinkedHashMap<>();
        for (Media media : mediaRepository.findAllByResourceTypeAndResourceIdInOrderByDisplayOrderAscIdAsc(resourceType, resourceIds)) {
            grouped.computeIfAbsent(media.getResourceId(), ignored -> new ArrayList<>())
                    .add(MediaMapper.toDTO(media));
        }
        return grouped;
    }

    @Override
    public MediaContent loadContent(String slug) {
        Media media = mediaRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("media.not.found"));

        return MediaMapper.toContent(media, storage.load(media.getStorageKey()));
    }

    @Override
    @Transactional
    public void update(Long id, MediaUpdateRequest request) {
        Media media = mediaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("media.not.found"));

        media.setDescription(request.description());
        media.setDisplayOrder(request.displayOrder());
    }

    @Override
    @Transactional
    public List<MediaResponse> sync(MediaResourceType resourceType, Long resourceId, List<Long> mediaIds) {
        if (resourceType == null || resourceId == null)
            throw new InvalidResourceException("media.resource.invalid");

        List<Long> ids = mediaIds == null ? List.of() : mediaIds;
        if (new HashSet<>(ids).size() != ids.size())
            throw new InvalidResourceException("media.ids.duplicated");

        Map<Long, Media> requested = new HashMap<>();
        mediaRepository.findAllById(ids).forEach(m -> requested.put(m.getId(), m));

        for (int i = 0; i < ids.size(); i++) {
            Long id = ids.get(i);
            Media media = requested.get(id);
            if (media == null)
                throw new ResourceNotFoundException("media.not.found");

            media.setResourceType(resourceType);
            media.setResourceId(resourceId);
            media.setStatus(MediaStatus.SAVED);
            media.setDisplayOrder(i);
        }

        List<Media> removed = mediaRepository
                .findAllByResourceTypeAndResourceIdOrderByDisplayOrderAscIdAsc(resourceType, resourceId)
                .stream()
                .filter(m -> !requested.containsKey(m.getId()))
                .toList();
        deleteAll(removed);

        return ids.stream().map(requested::get).map(MediaMapper::toDTO).toList();
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Media media = mediaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("media.not.found"));

        deleteAll(List.of(media));
    }

    @Override
    @Transactional
    public void deleteByResource(MediaResourceType resourceType, Long resourceId) {
        deleteAll(mediaRepository.findAllByResourceTypeAndResourceIdOrderByDisplayOrderAscIdAsc(resourceType, resourceId));
    }

    @Transactional
    public void deleteAll(Collection<Media> medias) {
        if (medias.isEmpty())
            return;
        mediaRepository.deleteAll(medias);
        medias.forEach(m -> storage.delete(m.getStorageKey()));
    }

    private String generateStorageKey(String slug) {
        LocalDate today = LocalDate.now();
        return "%d/%02d/%s".formatted(today.getYear(), today.getMonthValue(), slug);
    }

    private String extractExtension(String filename) {
        if (filename == null)
            return "";
        int dot = filename.lastIndexOf('.');
        return dot >= 0 ? filename.substring(dot + 1).toLowerCase() : "";
    }

    private String sanitizeName(String name) {
        if (name == null)
            return null;
        String cleaned = name.substring(Math.max(name.lastIndexOf('/'), name.lastIndexOf('\\')) + 1)
                .replaceAll("\\p{Cntrl}", "")
                .strip();
        if (cleaned.isEmpty())
            return null;
        return cleaned.length() > 100 ? cleaned.substring(0, 100) : cleaned;
    }

}
