package com.prasanna.model;

import java.util.List;

public class WebsiteSpecification {

    private String html;
    private String css;
    private String javascript;
    private List<ImageSpecification> images;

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

    public List<ImageSpecification> getImages() {
        return images;
    }

    public void setImages(List<ImageSpecification> images) {
        this.images = images;
    }
}