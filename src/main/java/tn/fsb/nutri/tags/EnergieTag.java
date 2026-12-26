package tn.fsb.nutri.tags;

import javax.servlet.jsp.JspException;
import javax.servlet.jsp.PageContext;
import javax.servlet.jsp.tagext.SimpleTagSupport;
import java.io.IOException;

public class EnergieTag extends SimpleTagSupport {
    private double glucides;
    private double proteines;
    private double lipides;
    private String var;
    private String scope;

    public double getGlucides() {
        return glucides;
    }

    public void setGlucides(double glucides) {
        this.glucides = glucides;
    }

    public double getProteines() {
        return proteines;
    }

    public void setProteines(double proteines) {
        this.proteines = proteines;
    }

    public double getLipides() {
        return lipides;
    }

    public void setLipides(double lipides) {
        this.lipides = lipides;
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
        double calories = NutriUtils.calculerCalories(glucides, proteines, lipides);
        if (var != null && !var.trim().isEmpty()) {
            getJspContext().setAttribute(var.trim(), calories, resolveScope(scope));
        } else {
            getJspContext().getOut().print(String.format("%.1f", calories));
        }
    }
}
