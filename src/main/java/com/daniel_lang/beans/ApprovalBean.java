package com.daniel_lang.beans;

import com.daniel_lang.model.EmissionChangeRequest;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.util.List;

@Named
@RequestScoped
public class ApprovalBean {

    @Inject
    private EmissionService emissionService;

    @Inject
    private LoginBean loginBean;

    public List<EmissionChangeRequest> getPendingRequests() {
        if (!loginBean.isLoggedIn())
            return List.of();
        return emissionService.findRequestsForOwner(loginBean.getCurrentUser());
    }

    public long getPendingCount() {
        if (!loginBean.isLoggedIn())
            return 0;
        return emissionService.countRequestsForOwner(loginBean.getCurrentUser());
    }

    public String approve(Long id) {
        emissionService.approveRequest(id);
        return "/secured/approvals?faces-redirect=true";
    }

    public String reject(Long id) {
        emissionService.rejectRequest(id);
        return "/secured/approvals?faces-redirect=true";
    }

    public boolean isLoggedIn() {
        return loginBean.isLoggedIn();
    }
}
