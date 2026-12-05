package factupro.xml;

import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;
import java.io.InputStream;
import java.io.OutputStream;

/** Bonus du chapitre 1 : transformation XML -> HTML avec XSLT 1.0 (JAXP/TrAX). */
public final class TransformationXslt {

    private TransformationXslt() {}

    public static void transformer(InputStream xml, InputStream xsl, OutputStream html) throws Exception {
        Transformer t = TransformerFactory.newInstance().newTransformer(new StreamSource(xsl));
        t.transform(new StreamSource(xml), new StreamResult(html));
    }
}
