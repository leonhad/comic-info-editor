package com.github.leonhad.document;

import org.junit.jupiter.api.Test;
import org.xml.sax.SAXException;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertThrows;

class DocumentXmlSecurityTest {

    @Test
    void rejectsDoctypesAndExternalEntities() throws Exception {
        var xml = "<!DOCTYPE ComicInfo [<!ENTITY external SYSTEM 'file:///should-not-be-read'>]>"
                + "<ComicInfo>&external;</ComicInfo>";
        var input = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));

        assertThrows(SAXException.class, () -> Document.createSecureDocumentBuilderFactory()
                .newDocumentBuilder().parse(input));
    }
}