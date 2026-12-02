/*
 * Copyright © 2015 The Gravitee team (http://gravitee.io)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package io.gravitee.policy.mock.utils;

import io.gravitee.policy.mock.json.JSONArray;
import io.gravitee.policy.mock.json.JSONException;
import io.gravitee.policy.mock.json.JSONObject;
import java.io.StringReader;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.xml.sax.InputSource;

/**
 * @author David BRASSELY (brasseld at gmail.com)
 * @author GraviteeSource Team
 */
public class StringUtils {

    private static final DocumentBuilderFactory XML_FACTORY = newSecureDocumentBuilderFactory();

    private static DocumentBuilderFactory newSecureDocumentBuilderFactory() {
        // The JDK parser, whatever other parser sits on the classpath: it supports every feature and attribute below.
        DocumentBuilderFactory factory = DocumentBuilderFactory.newDefaultInstance();
        factory.setValidating(false);
        factory.setNamespaceAware(true);
        try {
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            // Redundant with disallow-doctype-decl, kept so dropping that line alone does not re-enable external resolution.
            factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
            factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
            factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
        } catch (ParserConfigurationException | IllegalArgumentException e) {
            throw new IllegalStateException("Unable to configure a secure XML parser", e);
        }
        factory.setXIncludeAware(false);
        factory.setExpandEntityReferences(false);
        return factory;
    }

    public static boolean isJSON(String content) {
        try {
            new JSONObject(content);
        } catch (JSONException ex) {
            try {
                new JSONArray(content);
            } catch (JSONException ex1) {
                return false;
            }
        }

        return true;
    }

    public static boolean isXML(String content) {
        try {
            XML_FACTORY.newDocumentBuilder().parse(new InputSource(new StringReader(content)));
            return true;
        } catch (Exception ex) {
            return false;
        }
    }
}
