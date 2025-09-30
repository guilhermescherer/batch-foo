package com.guilhermescherer.batchfoo.processor;

import com.guilhermescherer.batchfoo.model.BatchFooModel;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

@Component
public class BatchFooProcessor implements ItemProcessor<BatchFooModel, BatchFooModel> {

    private static final String VIP_ENTRANCE_TYPE = "vip";

    @Override
    public BatchFooModel process(BatchFooModel item) throws Exception {
        if (VIP_ENTRANCE_TYPE.equalsIgnoreCase(item.getEntranceType())) {
            item.setTax(130.0);
        } else {
            item.setTax(50.0);
        }

        return item;
    }
}
