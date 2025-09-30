package com.guilhermescherer.batchfoo.config;

import com.guilhermescherer.batchfoo.mapper.BatchFooMapper;
import com.guilhermescherer.batchfoo.model.BatchFooModel;
import com.guilhermescherer.batchfoo.processor.BatchFooProcessor;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.database.BeanPropertyItemSqlParameterSourceProvider;
import org.springframework.batch.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.batch.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;

@Configuration
public class ImportJobConfig {

    @Bean
    public Job job(Step initialStep, Step moveFileStep, JobRepository jobRepository) {
        return new JobBuilder("batch-foo", jobRepository)
                .start(initialStep)
                .next(moveFileStep)
                .incrementer(new RunIdIncrementer())
                .build();
    }

    @Bean
    public Step initialStep(ItemReader<BatchFooModel> reader, ItemWriter<BatchFooModel> writer, JobRepository jobRepository,
                            PlatformTransactionManager transactionManager, BatchFooProcessor batchFooProcessor) {
        return new StepBuilder("initial-step", jobRepository)
                .<BatchFooModel, BatchFooModel>chunk(200, transactionManager)
                .reader(reader)
                .processor(batchFooProcessor)
                .writer(writer)
                .build();
    }

    @Bean
    public Step moveFileStep(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
        return new StepBuilder("move-file-step", jobRepository)
                .tasklet(moveFileTasklet(), transactionManager)
                .build();
    }

    @Bean
    public Tasklet moveFileTasklet() {
        return ((contribution, chunkContext) -> {
            // TODO: Move file
            return RepeatStatus.FINISHED;
        });
    }

    @Bean
    public ItemReader<BatchFooModel> reader() {
        return new FlatFileItemReaderBuilder<BatchFooModel>()
                .name("reader-csv")
                .resource(new FileSystemResource("files/data.csv"))
                .comments("--")
                .delimited()
                .delimiter(";")
                .names("cpf", "customerName", "birthDate", "event", "eventDate", "entranceType", "value")
                .fieldSetMapper(new BatchFooMapper())
                .build();
    }

    @Bean
    public ItemWriter<BatchFooModel> writer(DataSource dataSource) {
        return new JdbcBatchItemWriterBuilder<BatchFooModel>()
                .dataSource(dataSource)
                .sql("""
                        INSERT INTO batch_foo
                            (cpf, customer_name, birth_date, event, event_date, entrance_type, value, tax)
                        VALUES
                            (:cpf, :customerName, :birthDate, :event, :eventDate, :entranceType, :value, :tax)
                        """)
                .itemSqlParameterSourceProvider(new BeanPropertyItemSqlParameterSourceProvider<>())
                .build();
    }
}
