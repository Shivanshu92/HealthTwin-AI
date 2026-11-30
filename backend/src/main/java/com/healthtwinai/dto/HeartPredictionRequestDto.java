package com.healthtwinai.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class HeartPredictionRequestDto {

    private String patientId;

    @NotNull(message = "Age is required")
    @Min(18) @Max(120)
    private Integer age;

    @NotNull(message = "Sex is required")
    @Min(0) @Max(1)
    private Integer sex; // 1 = male, 0 = female

    @NotNull(message = "Chest pain type is required")
    @Min(0) @Max(3)
    private Integer cp; // 0-3

    @NotNull(message = "Resting blood pressure is required")
    @DecimalMin("60.0") @DecimalMax("240.0")
    private Double trestbps;

    @NotNull(message = "Serum cholesterol is required")
    @DecimalMin("100.0") @DecimalMax("600.0")
    private Double chol;

    @Min(0) @Max(1)
    private Integer fbs = 0;

    @Min(0) @Max(2)
    private Integer restecg = 0;

    @NotNull(message = "Max heart rate is required")
    @DecimalMin("50.0") @DecimalMax("240.0")
    private Double thalach;

    @Min(0) @Max(1)
    private Integer exang = 0;

    @DecimalMin("0.0") @DecimalMax("10.0")
    private Double oldpeak = 0.0;

    @Min(0) @Max(2)
    private Integer slope = 1;

    @Min(0) @Max(4)
    private Integer ca = 0;

    @Min(0) @Max(3)
    private Integer thal = 2;

    public HeartPredictionRequestDto() {}

    public String getPatientId() { return patientId; }
    public void setPatientId(String patientId) { this.patientId = patientId; }

    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }

    public Integer getSex() { return sex; }
    public void setSex(Integer sex) { this.sex = sex; }

    public Integer getCp() { return cp; }
    public void setCp(Integer cp) { this.cp = cp; }

    public Double getTrestbps() { return trestbps; }
    public void setTrestbps(Double trestbps) { this.trestbps = trestbps; }

    public Double getChol() { return chol; }
    public void setChol(Double chol) { this.chol = chol; }

    public Integer getFbs() { return fbs; }
    public void setFbs(Integer fbs) { this.fbs = fbs; }

    public Integer getRestecg() { return restecg; }
    public void setRestecg(Integer restecg) { this.restecg = restecg; }

    public Double getThalach() { return thalach; }
    public void setThalach(Double thalach) { this.thalach = thalach; }

    public Integer getExang() { return exang; }
    public void setExang(Integer exang) { this.exang = exang; }

    public Double getOldpeak() { return oldpeak; }
    public void setOldpeak(Double oldpeak) { this.oldpeak = oldpeak; }

    public Integer getSlope() { return slope; }
    public void setSlope(Integer slope) { this.slope = slope; }

    public Integer getCa() { return ca; }
    public void setCa(Integer ca) { this.ca = ca; }

    public Integer getThal() { return thal; }
    public void setThal(Integer thal) { this.thal = thal; }
}
