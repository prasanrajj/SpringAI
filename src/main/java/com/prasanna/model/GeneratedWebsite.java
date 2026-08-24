package com.prasanna.model;

import java.util.Map;

public class GeneratedWebsite {

    private String html;
    private String css;
    private String javascript;

    /*
     * path -> Base64 image data
     *
     * Example:
     * images/hero.png -> iVBORw0KGgo...
     */
    private Map<String, String> images;

    public String getHtml() {
        return html;
    }

    public void setHtml(String html) {
        this.html = html;
    }

    public String getCss() {
        return css;
    }

    public void setCss(String css) {
        this.css = css;
    }

    public String getJavascript() {
        return javascript;
    }

    public void setJavascript(String javascript) {
        this.javascript = javascript;
    }

    public Map<String, String> getImages() {
        return images;
    }

    public void setImages(Map<String, String> images) {
        this.images = images;
    }
}