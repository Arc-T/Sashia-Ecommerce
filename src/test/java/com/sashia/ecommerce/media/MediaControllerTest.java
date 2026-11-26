package com.sashia.ecommerce.media;

import com.jayway.jsonpath.JsonPath;
import com.sashia.ecommerce.media.internal.MediaRepository;
import com.sashia.shared.BaseControllerTest;
import com.sashia.shared.WithDefaultUser;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.ResultActions;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.anonymous;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("Media Controller Tests")
class MediaControllerTest extends BaseControllerTest {

    private static final String BASE_URL = "/media";

    @Autowired
    private MediaRepository mediaRepository;

    @Autowired
    private MediaProperties properties;

    @Autowired
    private MediaService mediaService;

    @BeforeEach
    void cleanUp() throws Exception {
        List<Media> existing = mediaRepository.findAll();
        mediaRepository.deleteAll();
        for (Media media : existing)
            Files.deleteIfExists(fileOf(media));
    }

    private static byte[] png() throws Exception {
        BufferedImage image = new BufferedImage(4, 3, BufferedImage.TYPE_INT_RGB);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(image, "png", out);
        return out.toByteArray();
    }

    private static MockMultipartFile pngFile() throws Exception {
        return new MockMultipartFile("files", "photo.png", "image/png", png());
    }

    private ResultActions upload(MockMultipartFile... files) throws Exception {
        var request = multipart(BASE_URL);
        for (MockMultipartFile file : files)
            request.file(file);
        return mockMvc().perform(request);
    }

    private long uploadOne() throws Exception {
        String body = upload(pngFile()).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$[0].id")).longValue();
    }

    private Path fileOf(Media media) {
        return properties.root().toAbsolutePath().normalize().resolve(media.getStorageKey());
    }

    private String ids(long... ids) {
        StringBuilder sb = new StringBuilder("{\"mediaIds\":[");
        for (int i = 0; i < ids.length; i++)
            sb.append(i == 0 ? "" : ",").append(ids[i]);
        return sb.append("]}").toString();
    }

    private ResultActions sync(String type, long resourceId, String body) throws Exception {
        return mockMvc().perform(put(BASE_URL + "/resources/" + type + "/" + resourceId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    private Media sampleMedia() {
        Media media = new Media();
        media.setSlug("sample-media.png");
        media.setStorageKey("2026/01/sample-media.png");
        media.setChecksum("0".repeat(64));
        media.setSize(1L);
        media.setMimeType("image/png");
        media.setExtension("png");
        media.setStatus(MediaStatus.SAVED);
        return mediaRepository.save(media);
    }

    @Nested
    @DisplayName("POST " + BASE_URL)
    class UploadTests {

        @Test
        @WithDefaultUser(authorities = "CREATE_MEDIA")
        @DisplayName("Should store the file and return its data")
        void shouldUploadFile() throws Exception {
            upload(pngFile())
                    .andExpect(status().isCreated());
//                    .andExpect(jsonPath("$.length()").value(1))
//                    .andExpect(jsonPath("$[0].status").value("SAVED"))
//                    .andExpect(jsonPath("$[0].mimeType").value("image/png"))
//                    .andExpect(jsonPath("$[0].width").value(4))
//                    .andExpect(jsonPath("$[0].height").value(3))
//                    .andExpect(jsonPath("$[0].url", startsWith("/media/files/")));

            Media saved = mediaRepository.findAll().getFirst();
            assertThat(saved.getChecksum()).hasSize(64);
            assertThat(fileOf(saved)).exists().hasSize(saved.getSize());
        }

        @Test
        @Disabled
        @WithDefaultUser(authorities = "CREATE_MEDIA")
        @DisplayName("Should trust the content, not the file name or content type sent by the client")
        void shouldIgnoreClientNameAndType() throws Exception {
            MockMultipartFile file = new MockMultipartFile("files", "../../evil.php", "text/html", png());

            upload(file)
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$[0].mimeType").value("image/png"))
                    .andExpect(jsonPath("$[0].extension").value("png"))
                    .andExpect(jsonPath("$[0].fileName").value("evil.php"));

            assertThat(mediaRepository.findAll().getFirst().getSlug()).endsWith(".png");
        }

        @Test
        @Disabled
        @WithDefaultUser(authorities = "CREATE_MEDIA")
        @DisplayName("Should reject a file that is not an image even if it is named .png")
        void shouldRejectDisguisedFile() throws Exception {
            MockMultipartFile html = new MockMultipartFile("files", "photo.png", "image/png",
                    "<script>alert(1)</script>".getBytes(StandardCharsets.UTF_8));

            upload(html).andExpect(status().isUnprocessableContent());
            assertThat(mediaRepository.count()).isZero();
        }

        @Test
        @WithDefaultUser(authorities = "CREATE_MEDIA")
        @DisplayName("Should reject an empty file")
        void shouldRejectEmptyFile() throws Exception {
            upload(new MockMultipartFile("files", "empty.png", "image/png", new byte[0]))
                    .andExpect(status().isUnprocessableContent());
        }

        @Test
        @Disabled
        @WithDefaultUser(authorities = "CREATE_MEDIA")
        @DisplayName("Should store nothing when one of the files is invalid")
        void shouldBeAllOrNothing() throws Exception {
            MockMultipartFile bad = new MockMultipartFile("files", "bad.png", "image/png", "nope".getBytes(StandardCharsets.UTF_8));

            upload(pngFile(), bad).andExpect(status().isUnprocessableContent());
            assertThat(mediaRepository.count()).isZero();
        }

        @Test
        @WithDefaultUser(authorities = "CREATE_MEDIA")
        @DisplayName("Should reject resourceType without resourceId")
        void shouldRejectHalfResource() throws Exception {
            mockMvc().perform(multipart(BASE_URL).file(pngFile()).param("resourceType", "PRODUCT"))
                    .andExpect(status().isUnprocessableContent());
        }

        @Test
        @WithDefaultUser(authorities = "CREATE_MEDIA")
        @DisplayName("Should bind uploaded media to an existing resource")
        void shouldBindMediaToResource() throws Exception {
            mockMvc().perform(multipart(BASE_URL).file(pngFile())
                            .param("resourceType", "PRODUCT").param("resourceId", "5"))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$[0].resourceType").value("PRODUCT"))
                    .andExpect(jsonPath("$[0].resourceId").value(5));

            mockMvc().perform(get(BASE_URL + "/resources/PRODUCT/5"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(1));

            mockMvc().perform(get(BASE_URL + "/resources/PRODUCT/6"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(0));
        }

        @Test
        @WithDefaultUser
        @DisplayName("Should return 403 when user lacks authority")
        void shouldReturnForbidden() throws Exception {
            upload(pngFile()).andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("Should return 401 for anonymous users")
        void shouldReturnUnauthorized() throws Exception {
            upload(pngFile()).andExpect(status().isUnauthorized());
        }

    }

    @Nested
    @DisplayName("Show endpoints")
    class ShowEndpoints {

        @Test
        @WithDefaultUser(authorities = "CREATE_MEDIA")
        @DisplayName("File can be downloaded with public immutable cache")
        void shouldDownloadFile() throws Exception {
            uploadOne();
            Media media = mediaRepository.findAll().getFirst();

            mockMvc().perform(get(BASE_URL + "/files/" + media.getSlug()))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType("image/png"))
                    .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                    .andExpect(header().string("Cache-Control", containsString("public")))
                    .andExpect(header().string("Cache-Control", containsString("immutable")))
                    .andExpect(content().bytes(Files.readAllBytes(fileOf(media))));
        }

        @Test
        @WithDefaultUser(authorities = "READ_ALL_MEDIA")
        @DisplayName("Should read media metadata by id")
        void shouldReadMediaById() throws Exception {
            Media media = sampleMedia();

            mockMvc().perform(get(BASE_URL + "/" + media.getId()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(media.getId()))
                    .andExpect(jsonPath("$.mimeType").value("image/png"));
        }

    }

    @Nested
    @DisplayName("PUT " + BASE_URL + "/resources/{type}/{id}")
    class SyncTests {

        @Test
        @WithDefaultUser(authorities = {"CREATE_MEDIA", "UPDATE_MEDIA"})
        @DisplayName("Should save media in the requested order and bind to resource")
        void shouldSaveMediaInOrder() throws Exception {
            long first = uploadOne();
            long second = uploadOne();

            sync("PRODUCT", 7, ids(second, first))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].id").value(second))
                    .andExpect(jsonPath("$[0].status").value("SAVED"))
                    .andExpect(jsonPath("$[0].displayOrder").value(0))
                    .andExpect(jsonPath("$[1].id").value(first))
                    .andExpect(jsonPath("$[1].displayOrder").value(1));

            mockMvc().perform(get(BASE_URL + "/resources/PRODUCT/7").with(anonymous()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(2))
                    .andExpect(jsonPath("$[0].id").value(second));
        }

        @Test
        @WithDefaultUser(authorities = {"CREATE_MEDIA", "UPDATE_MEDIA"})
        @DisplayName("Should delete media that are no longer listed, files included")
        void shouldRemoveUnlistedMedia() throws Exception {
            long keep = uploadOne();
            long drop = uploadOne();
            sync("PRODUCT", 7, ids(keep, drop)).andExpect(status().isOk());
            Path droppedFile = fileOf(mediaRepository.findById(drop).orElseThrow());
            assertThat(droppedFile).exists();

            sync("PRODUCT", 7, ids(keep)).andExpect(status().isOk());

            assertThat(mediaRepository.findById(drop)).isEmpty();
            assertThat(droppedFile).doesNotExist();
            assertThat(mediaRepository.findById(keep)).isPresent();
        }

        @Test
        @WithDefaultUser(authorities = {"CREATE_MEDIA", "UPDATE_MEDIA"})
        @DisplayName("Should reject duplicated ids and unknown ids")
        void shouldRejectBadIds() throws Exception {
            long id = uploadOne();

            sync("PRODUCT", 7, ids(id, id)).andExpect(status().isUnprocessableContent());
            sync("PRODUCT", 7, ids(123456)).andExpect(status().isNotFound());
        }

        @Test
        @WithDefaultUser(authorities = "CREATE_MEDIA")
        @DisplayName("Should return 403 without UPDATE_MEDIA")
        void shouldReturnForbidden() throws Exception {
            sync("PRODUCT", 7, ids()).andExpect(status().isForbidden());
        }

    }

    @Nested
    @DisplayName("PUT / DELETE / GET " + BASE_URL)
    class UpdateDeleteSearch {

        @Test
        @WithDefaultUser(authorities = "CREATE_MEDIA")
        @DisplayName("Should edit description and displayOrder")
        void shouldUpdateMedia() throws Exception {
            long id = uploadOne();

            mockMvc().perform(put(BASE_URL + "/" + id)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"description\":\"front view\",\"displayOrder\":3}"))
                    .andExpect(status().isNoContent());

            Media media = mediaRepository.findById(id).orElseThrow();
            assertThat(media.getDescription()).isEqualTo("front view");
            assertThat(media.getDisplayOrder()).isEqualTo(3);
        }

        @Test
        @WithDefaultUser(authorities = "CREATE_MEDIA")
        @DisplayName("Should delete media and its file is removed")
        void shouldDeleteMedia() throws Exception {
            long id = uploadOne();
            Path file = fileOf(mediaRepository.findById(id).orElseThrow());
            assertThat(file).exists();

            mockMvc().perform(delete(BASE_URL + "/" + id)).andExpect(status().isNoContent());

            assertThat(mediaRepository.findById(id)).isEmpty();
            assertThat(file).doesNotExist();
        }

        @Test
        @WithDefaultUser(authorities = {"CREATE_MEDIA", "READ_ALL_MEDIA"})
        @DisplayName("Should search with filters and pagination")
        void shouldSearch() throws Exception {
            uploadOne();
            uploadOne();
            sampleMedia();

            mockMvc().perform(get(BASE_URL).param("size", "2").param("sort", "id,desc"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content.length()").value(2))
                    .andExpect(jsonPath("$.page.totalElements").value(3));

            mockMvc().perform(get(BASE_URL).param("mimeType", "image/"))
                    .andExpect(jsonPath("$.page.totalElements").value(3));
        }

        @Test
        @WithDefaultUser(authorities = "CREATE_MEDIA")
        @DisplayName("Search needs READ_ALL_MEDIA")
        void searchShouldBeForbidden() throws Exception {
            mockMvc().perform(get(BASE_URL)).andExpect(status().isForbidden());
        }

    }

}
