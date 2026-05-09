package com.lifeguard.models.firebase;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class FirestoreDocument {

    private String name;
    private Map<String, FieldValue> fields;
    private String createTime;
    private String updateTime;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class FieldValue {
        private String stringValue;
        private String integerValue;
        private Boolean booleanValue;
        private Double doubleValue;
        private Map<String, FieldValue> mapValue;

        public static FieldValue ofString(String value) {
            return FieldValue.builder().stringValue(value).build();
        }

        public static FieldValue ofInteger(String value) {
            return FieldValue.builder().integerValue(value).build();
        }

        public static FieldValue ofBoolean(Boolean value) {
            return FieldValue.builder().booleanValue(value).build();
        }
    }
}
