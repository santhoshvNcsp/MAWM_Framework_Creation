package com.p09.framework.reporting;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;

import java.nio.file.Path;

/** Converts any local HTML file to PDF using headless Chromium (Playwright for Java). */
public final class HtmlToPdf {

    private HtmlToPdf() { }

    public static void convert(Path htmlFile, Path pdfFile) {
        try (Playwright playwright = Playwright.create()) {
            Browser browser = playwright.chromium().launch();   // headless by default
            Page page = browser.newPage();
            page.navigate(htmlFile.toAbsolutePath().toUri().toString());
            page.waitForLoadState();
            page.pdf(new Page.PdfOptions()
                    .setPath(pdfFile)
                    .setFormat("A4")
                    .setPrintBackground(true)       // keeps table header colours + bars
                    .setPreferCSSPageSize(true));   // honours @page { size:A4; margin:0 }
            browser.close();
        }
    }
}
