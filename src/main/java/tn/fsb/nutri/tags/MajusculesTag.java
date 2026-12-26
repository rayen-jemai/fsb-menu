package tn.fsb.nutri.tags;

import javax.servlet.jsp.JspException;
import javax.servlet.jsp.tagext.SimpleTagSupport;
import java.io.IOException;
import java.io.StringWriter;

public class MajusculesTag extends SimpleTagSupport {
    private boolean escapeXml = true;

    public boolean isEscapeXml() {
        return escapeXml;
    }

    public void setEscapeXml(boolean escapeXml) {
        this.escapeXml = escapeXml;
    }

    @Override
    public void doTag() throws JspException, IOException {
        if (getJspBody() == null) {
            return;
        }
        StringWriter writer = new StringWriter();
        getJspBody().invoke(writer);
        String result = writer.toString().toUpperCase();
        if (escapeXml) {
            result = result.replace("&", "&amp;")
                           .replace("<", "&lt;")
                           .replace(">", "&gt;")
                           .replace("\"", "&quot;")
                           .replace("'", "&#39;");
        }
        getJspContext().getOut().print(result);
    }
}
