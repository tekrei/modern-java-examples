package feedreader;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.ErrorHandler;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public final class FeedParser {
    public Feed parse(InputStream input) throws IOException {
        Document document;
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
            factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
            var builder = factory.newDocumentBuilder();
            builder.setErrorHandler(new ErrorHandler() {
                @Override
                public void warning(SAXParseException exception) throws SAXException {
                    throw exception;
                }

                @Override
                public void error(SAXParseException exception) throws SAXException {
                    throw exception;
                }

                @Override
                public void fatalError(SAXParseException exception) throws SAXException {
                    throw exception;
                }
            });
            document = builder.parse(input);
        } catch (ParserConfigurationException | SAXException exception) {
            throw new IOException("Unable to parse feed XML", exception);
        }

        Element root = document.getDocumentElement();
        return switch (localName(root)) {
            case "rss" -> parseRss(firstChild(root, "channel"));
            case "feed" -> parseAtom(root);
            default -> throw new IOException("Unsupported feed format: " + localName(root));
        };
    }

    private static Feed parseRss(Element channel) throws IOException {
        if (channel == null) {
            throw new IOException("RSS feed is missing its channel element");
        }
        List<FeedItem> items = new ArrayList<>();
        for (Element item : children(channel, "item")) {
            items.add(new FeedItem(
                    textOf(item, "title", "(untitled)"),
                    textOf(item, "link", ""),
                    textOf(item, "pubDate", ""),
                    textOf(item, "description", "")
            ));
        }
        return new Feed(textOf(channel, "title", "RSS feed"), items);
    }

    private static Feed parseAtom(Element root) {
        List<FeedItem> items = new ArrayList<>();
        for (Element entry : children(root, "entry")) {
            String summary = textOf(entry, "summary", "");
            if (summary.isEmpty()) {
                summary = textOf(entry, "content", "");
            }
            String published = textOf(entry, "updated", "");
            if (published.isEmpty()) {
                published = textOf(entry, "published", "");
            }
            items.add(new FeedItem(
                    textOf(entry, "title", "(untitled)"),
                    atomLink(entry),
                    published,
                    summary
            ));
        }
        return new Feed(textOf(root, "title", "Atom feed"), items);
    }

    private static String atomLink(Element entry) {
        String fallback = "";
        for (Element link : children(entry, "link")) {
            String href = link.getAttribute("href").strip();
            if (href.isEmpty()) {
                continue;
            }
            String relation = link.getAttribute("rel").strip();
            if (relation.isEmpty() || relation.equals("alternate")) {
                return href;
            }
            if (fallback.isEmpty()) {
                fallback = href;
            }
        }
        return fallback;
    }

    private static String textOf(Element parent, String name, String fallback) {
        Element child = firstChild(parent, name);
        if (child == null) {
            return fallback;
        }
        String value = child.getTextContent().strip();
        return value.isEmpty() ? fallback : value;
    }

    private static Element firstChild(Element parent, String name) {
        for (Element child : children(parent, name)) {
            return child;
        }
        return null;
    }

    private static List<Element> children(Element parent, String name) {
        List<Element> elements = new ArrayList<>();
        if (parent == null) {
            return elements;
        }
        NodeList nodes = parent.getChildNodes();
        for (int index = 0; index < nodes.getLength(); index++) {
            Node node = nodes.item(index);
            if (node instanceof Element element && localName(element).equals(name)) {
                elements.add(element);
            }
        }
        return elements;
    }

    private static String localName(Element element) {
        String name = element.getLocalName();
        if (name != null) {
            return name;
        }
        String qualifiedName = element.getTagName();
        int colon = qualifiedName.indexOf(':');
        return colon < 0 ? qualifiedName : qualifiedName.substring(colon + 1);
    }
}
