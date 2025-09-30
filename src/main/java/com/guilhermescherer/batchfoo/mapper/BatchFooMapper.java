package com.guilhermescherer.batchfoo.mapper;

import com.guilhermescherer.batchfoo.model.BatchFooModel;
import org.springframework.batch.item.file.mapping.FieldSetMapper;
import org.springframework.batch.item.file.transform.FieldSet;
import org.springframework.validation.BindException;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class BatchFooMapper implements FieldSetMapper<BatchFooModel> {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Override
    public BatchFooModel mapFieldSet(FieldSet fieldSet) throws BindException {
        BatchFooModel batchFoo = new BatchFooModel();

        batchFoo.setCpf(fieldSet.readString("cpf"));
        batchFoo.setCustomerName(fieldSet.readString("customerName"));
        batchFoo.setBirthDate(LocalDate.parse(fieldSet.readString("birthDate"), DATE_FORMATTER));
        batchFoo.setEvent(fieldSet.readString("event"));
        batchFoo.setEventDate(LocalDate.parse(fieldSet.readString("eventDate"), DATE_FORMATTER));
        batchFoo.setEntranceType(fieldSet.readString("entranceType"));
        batchFoo.setValue(fieldSet.readDouble("value"));

        return batchFoo;
    }
}
