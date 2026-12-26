package tn.fsb.nutri.tags;

import javax.servlet.jsp.JspException;
import javax.servlet.jsp.PageContext;
import javax.servlet.jsp.tagext.SimpleTagSupport;
import java.io.IOException;

public class NiveauTag extends SimpleTagSupport {
    private double valeur;
    private double objectif;
    private String var;
    private String scope;

    public double getValeur() {
        return valeur;
    }

    public void setValeur(double valeur) {
        this.valeur = valeur;
    }

    public double getObjectif() {
        return objectif;
    }

    public void setObjectif(double objectif) {
        this.objectif = objectif;
    }

    public String getVar() {
        return var;
    }

    public void setVar(String var) {
        this.var = var;
    }

    public String getScope() {
        return scope;
    }

    public void setScope(String scope) {
        this.scope = scope;
    }

    private int resolveScope(String scopeName) {
        if ("request".equalsIgnoreCase(scopeName)) {
            return PageContext.REQUEST_SCOPE;
        } else if ("session".equalsIgnoreCase(scopeName)) {
            return PageContext.SESSION_SCOPE;
        } else if ("application".equalsIgnoreCase(scopeName)) {
            return PageContext.APPLICATION_SCOPE;
        }
        return PageContext.PAGE_SCOPE;
    }

    @Override
    public void doTag() throws JspException, IOException {
        String niveau = NutriUtils.evaluerNiveau(valeur, objectif);
        if (var != null && !var.trim().isEmpty()) {
            getJspContext().setAttribute(var.trim(), niveau, resolveScope(scope));
        } else {
            getJspContext().getOut().print(niveau);
        }
    }
}
