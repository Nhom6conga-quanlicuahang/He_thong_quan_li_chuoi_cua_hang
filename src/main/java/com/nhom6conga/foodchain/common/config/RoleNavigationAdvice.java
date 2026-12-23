package com.nhom6conga.foodchain.common.config;

import com.nhom6conga.foodchain.common.constant.VaiTroConstant;
import com.nhom6conga.foodchain.common.util.SecurityUtils;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class RoleNavigationAdvice {

    @ModelAttribute("isSuperAdmin")
    public boolean isSuperAdmin(Authentication authentication) {
        return SecurityUtils.coVaiTro(authentication, VaiTroConstant.SUPER_ADMIN);
    }

    @ModelAttribute("isDirector")
    public boolean isDirector(Authentication authentication) {
        return SecurityUtils.coVaiTro(authentication, VaiTroConstant.DIRECTOR);
    }

    @ModelAttribute("isChainManager")
    public boolean isChainManager(Authentication authentication) {
        return SecurityUtils.coVaiTro(authentication, VaiTroConstant.CHAIN_MANAGER);
    }

    @ModelAttribute("isStoreManager")
    public boolean isStoreManager(Authentication authentication) {
        return SecurityUtils.coVaiTro(authentication, VaiTroConstant.STORE_MANAGER);
    }

    @ModelAttribute("isWarehouseManager")
    public boolean isWarehouseManager(Authentication authentication) {
        return SecurityUtils.coVaiTro(authentication, VaiTroConstant.WAREHOUSE_MANAGER);
    }

    @ModelAttribute("isWarehouseStaff")
    public boolean isWarehouseStaff(Authentication authentication) {
        return SecurityUtils.coVaiTro(authentication, VaiTroConstant.WAREHOUSE_STAFF);
    }

    @ModelAttribute("isCashier")
    public boolean isCashier(Authentication authentication) {
        return SecurityUtils.coVaiTro(authentication, VaiTroConstant.CASHIER);
    }

    @ModelAttribute("isCustomer")
    public boolean isCustomer(Authentication authentication) {
        return SecurityUtils.coVaiTro(authentication, VaiTroConstant.CUSTOMER);
    }

    @ModelAttribute("isCustomerOnly")
    public boolean isCustomerOnly(Authentication authentication) {
        return SecurityUtils.coVaiTro(authentication, VaiTroConstant.CUSTOMER)
                && !SecurityUtils.coVaiTro(authentication, VaiTroConstant.SUPER_ADMIN)
                && !SecurityUtils.coVaiTro(authentication, VaiTroConstant.DIRECTOR)
                && !SecurityUtils.coVaiTro(authentication, VaiTroConstant.CHAIN_MANAGER)
                && !SecurityUtils.coVaiTro(authentication, VaiTroConstant.STORE_MANAGER)
                && !SecurityUtils.coVaiTro(authentication, VaiTroConstant.WAREHOUSE_MANAGER)
                && !SecurityUtils.coVaiTro(authentication, VaiTroConstant.WAREHOUSE_STAFF)
                && !SecurityUtils.coVaiTro(authentication, VaiTroConstant.CASHIER)
                && !SecurityUtils.coVaiTro(authentication, VaiTroConstant.ACCOUNTANT);
    }

    @ModelAttribute("isAccountant")
    public boolean isAccountant(Authentication authentication) {
        return SecurityUtils.coVaiTro(authentication, VaiTroConstant.ACCOUNTANT);
    }

    @ModelAttribute("currentUsername")
    public String currentUsername(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }
        String name = authentication.getName();
        return "anonymousUser".equals(name) ? null : name;
    }

    @ModelAttribute("currentRoleDisplay")
    public String currentRoleDisplay(Authentication authentication) {
        if (SecurityUtils.coVaiTro(authentication, VaiTroConstant.SUPER_ADMIN)) return "Quản trị viên";
        if (SecurityUtils.coVaiTro(authentication, VaiTroConstant.DIRECTOR)) return "Giám đốc";
        if (SecurityUtils.coVaiTro(authentication, VaiTroConstant.CHAIN_MANAGER)) return "Quản lý chuỗi";
        if (SecurityUtils.coVaiTro(authentication, VaiTroConstant.STORE_MANAGER)) return "Quản lý cửa hàng";
        if (SecurityUtils.coVaiTro(authentication, VaiTroConstant.WAREHOUSE_MANAGER)) return "Quản lý kho";
        if (SecurityUtils.coVaiTro(authentication, VaiTroConstant.WAREHOUSE_STAFF)) return "Nhân viên kho";
        if (SecurityUtils.coVaiTro(authentication, VaiTroConstant.CASHIER)) return "Thu ngân";
        if (SecurityUtils.coVaiTro(authentication, VaiTroConstant.ACCOUNTANT)) return "Kế toán";
        if (SecurityUtils.coVaiTro(authentication, VaiTroConstant.CUSTOMER)) return "Khách hàng";
        return "Thành viên";
    }
}
