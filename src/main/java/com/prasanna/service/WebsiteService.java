package com.prasanna.service;

import com.prasanna.model.GeneratedWebsite;
import com.prasanna.model.ImageSpecification;
import com.prasanna.model.WebsiteSpecification;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class WebsiteService {

    private final ChatClient chatClient;
    private final GeminiImageService imageService;

    public WebsiteService(
            ChatClient chatClient,
            GeminiImageService imageService) {

        this.chatClient = chatClient;
        this.imageService = imageService;
    }

    public GeneratedWebsite generateWebsite(
            String userPrompt) {

        WebsiteSpecification specification =
                createWebsiteSpecification(userPrompt);

        Map<String, String> images =
                new LinkedHashMap<>();

        if (specification.getImages() != null) {

            for (ImageSpecification image :
                    specification.getImages()) {

                GeminiImageService.ImageResult result =
                        imageService.generate(
                                image.getPrompt()
                        );

                images.put(
                        image.getPath(),
                        result.base64()
                );
            }
        }

        GeneratedWebsite website =
                new GeneratedWebsite();

        website.setHtml(
                specification.getHtml()
        );

        website.setCss(
                specification.getCss()
        );

        website.setJavascript(
                specification.getJavascript()
        );

        website.setImages(images);

        return website;
    }

    private WebsiteSpecification createWebsiteSpecification(
            String userPrompt) {

        String systemPrompt = """
                You are an expert senior web designer,
                frontend engineer and UX designer.

                Your job is to create a COMPLETE,
                PROFESSIONAL WEBSITE from the user's description.

                USER DESCRIPTION:
                %s

                ================================
                WEBSITE REQUIREMENTS
                ================================

                Generate:

                1. html
                2. css
                3. javascript
                4. image specifications

                ================================
                HTML
                ================================

                The HTML must:

                - Be a complete HTML5 document.
                - Use semantic HTML.
                - Have a professional navigation bar.
                - Have an appropriate hero section.
                - Have sections appropriate to the user's request.
                - Have a professional footer.
                - Reference the CSS as:

                  css/style.css

                - Reference JavaScript as:

                  js/script.js

                - Use ONLY the image paths supplied by
                  the image specifications.

                ================================
                CSS
                ================================

                Create a genuinely professional design.

                Do NOT create a plain beginner website.

                Include:

                - Responsive design
                - Mobile layout
                - Desktop layout
                - Modern typography
                - Excellent spacing
                - Professional color system
                - Buttons
                - Cards where appropriate
                - Hover effects
                - Smooth transitions
                - Appropriate shadows
                - Strong visual hierarchy
                - Attractive hero section
                - Professional navigation
                - Professional footer

                Do not use Bootstrap.

                Do not use Tailwind.

                Use normal CSS.

                ================================
                JAVASCRIPT
                ================================

                Add useful frontend functionality where
                appropriate.

                Examples:

                - Mobile navigation
                - Smooth scrolling
                - FAQ interaction
                - Tabs
                - Modal
                - Form validation
                - Menu interaction

                Do not add JavaScript unnecessarily.

                ================================
                IMAGES
                ================================

                Decide which images are genuinely useful
                for the website.

                Normally create between 1 and 5 images.

                Each image must have:

                path:
                images/<filename>.png

                prompt:
                A detailed professional image-generation
                prompt describing exactly what should be created.

                Image prompts should be suitable for
                commercial-quality website imagery.

                ================================
                IMPORTANT
                ================================

                The result must be a complete usable website.

                Do not mention that you are an AI.

                Do not explain your answer.

                Return ONLY the requested structured data.
                """.formatted(userPrompt);

        return chatClient.prompt()
                .user(systemPrompt)
                .call()
                .entity(
                        WebsiteSpecification.class,
                        spec -> spec
                                .useProviderStructuredOutput()
                                .validateSchema()
                );
    }

    public String buildPreviewHtml(
            GeneratedWebsite website) {

        String html =
                website.getHtml();

        /*
         * Put CSS directly into the preview.
         * This makes the iframe self-contained.
         */
        html = html.replace(
                "<link rel=\"stylesheet\" href=\"css/style.css\">",
                "<style>\n"
                        + website.getCss()
                        + "\n</style>"
        );

        html = html.replace(
                "<link rel=\"stylesheet\" href=\"./css/style.css\">",
                "<style>\n"
                        + website.getCss()
                        + "\n</style>"
        );

        /*
         * Put JavaScript directly into preview.
         */
        html = html.replace(
                "<script src=\"js/script.js\"></script>",
                "<script>\n"
                        + website.getJavascript()
                        + "\n</script>"
        );

        html = html.replace(
                "<script src=\"./js/script.js\"></script>",
                "<script>\n"
                        + website.getJavascript()
                        + "\n</script>"
        );

        /*
         * Replace image file paths with Base64 data URLs
         * for live preview.
         */
        if (website.getImages() != null) {

            for (Map.Entry<String, String> entry :
                    website.getImages().entrySet()) {

                String path =
                        entry.getKey();

                String base64 =
                        entry.getValue();

                String dataUrl =
                        "data:image/png;base64,"
                                + base64;

                html = html.replace(
                        path,
                        dataUrl
                );

                html = html.replace(
                        "./" + path,
                        dataUrl
                );
            }
        }

        return html;
    }

    public byte[] createZip(
            GeneratedWebsite website)
            throws Exception {

        java.io.ByteArrayOutputStream output =
                new java.io.ByteArrayOutputStream();

        java.util.zip.ZipOutputStream zip =
                new java.util.zip.ZipOutputStream(
                        output
                );

        addTextFile(
                zip,
                "index.html",
                website.getHtml()
        );

        addTextFile(
                zip,
                "css/style.css",
                website.getCss()
        );

        addTextFile(
                zip,
                "js/script.js",
                website.getJavascript()
        );

        if (website.getImages() != null) {

            for (Map.Entry<String, String> entry :
                    website.getImages().entrySet()) {

                byte[] image =
                        Base64.getDecoder()
                                .decode(entry.getValue());

                addBinaryFile(
                        zip,
                        entry.getKey(),
                        image
                );
            }
        }

        zip.close();

        return output.toByteArray();
    }

    private void addTextFile(
            java.util.zip.ZipOutputStream zip,
            String path,
            String content)
            throws Exception {

        zip.putNextEntry(
                new java.util.zip.ZipEntry(path)
        );

        zip.write(
                content.getBytes(
                        java.nio.charset.StandardCharsets.UTF_8
                )
        );

        zip.closeEntry();
    }

    private void addBinaryFile(
            java.util.zip.ZipOutputStream zip,
            String path,
            byte[] data)
            throws Exception {

        zip.putNextEntry(
                new java.util.zip.ZipEntry(path)
        );

        zip.write(data);

        zip.closeEntry();
    }
}