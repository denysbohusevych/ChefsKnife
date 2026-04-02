package com.bohusevich.chefsknife.dto.experiment;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class ExperimentAttachmentsPatchDto {
    private List<String> attachmentUrls = new ArrayList<>();
}
