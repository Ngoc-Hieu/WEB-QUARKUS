package quarkus.haui.controller;

import io.quarkus.security.identity.SecurityIdentity;
import jakarta.inject.Inject;
import quarkus.haui.util.TemplateSecurityHelper;

public abstract class BaseController {

    @Inject
    private SecurityIdentity identity;

    protected TemplateSecurityHelper.SecurityHelper security() {
        return new TemplateSecurityHelper.SecurityHelper(identity);
    }
}