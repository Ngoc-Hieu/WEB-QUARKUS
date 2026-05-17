package quarkus.haui.model.support;

import java.time.LocalDate;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;

import jakarta.persistence.Table;

@Entity
@Table(name = "SYSTEM_CONFIGURATIONS")
public class SystemConfiguration extends PanacheEntityBase {
    @Id
    @Column(name = "config_key")
    private Integer configKey;

    @Column(name = "config_value")
    private String configValue;
    private String description;
    @Column(name = "updated_at")
    private LocalDate updatedAt;

    public SystemConfiguration() {
    }

    public SystemConfiguration(Integer configKey, String configValue, String description, LocalDate updatedAt) {
        this.configKey = configKey;
        this.configValue = configValue;
        this.description = description;
        this.updatedAt = updatedAt;
    }

    public Integer getConfigKey() {
        return configKey;
    }

    public void setConfigKey(Integer configKey) {
        this.configKey = configKey;
    }

    public String getConfigValue() {
        return configValue;
    }

    public void setConfigValue(String configValue) {
        this.configValue = configValue;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDate updatedAt) {
        this.updatedAt = updatedAt;
    }
}
