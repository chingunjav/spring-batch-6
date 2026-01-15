package com.chiba.SpringBatch6;

import jakarta.annotation.PostConstruct;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.listener.ChunkListener;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.repository.support.JobRepositoryFactoryBean;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.batch.infrastructure.item.ItemReader;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.batch.infrastructure.item.support.ListItemReader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;
import java.util.List;

@Configuration
public class BatchConfig {
//    @Autowired
//    private ApplicationContext context;
    @Bean
    public Job simpleJob(JobRepository jobRepository, Step simpleStep) {
        return new JobBuilder("simpleJob-3", jobRepository)
                .start(simpleStep)
                .build();
    }
//    @PostConstruct
//    public void checkRepository() {
//        JobRepository repo = context.getBean(JobRepository.class);
//        System.out.println("JobRepository class = " + repo.getClass());
//    }

    @Bean
    public ChunkListener chunkListener() {
        return new ChunkListener() {
            @SuppressWarnings("removal")
            @Override
            public void beforeChunk(ChunkContext context) {
                System.out.println(">>> CHUNK BEGIN");
            }
            @SuppressWarnings("removal")
            @Override
            public void afterChunk(ChunkContext context) {
                System.out.println("<<< CHUNK COMMIT");
            }
            @SuppressWarnings("removal")
            @Override
            public void afterChunkError(ChunkContext context) {
                System.out.println("!!! CHUNK ERROR");
            }
        };
    }
    @SuppressWarnings("removal")
    @Bean
    public Step simpleStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager) {

        return new StepBuilder("simpleStep", jobRepository)
                .<String, String>chunk(2, transactionManager)
                .reader(itemReader())
                .processor(itemProcessor())
                .writer(itemWriter())
                .listener(chunkListener())
                .build();
    }

    @Bean
    public ItemReader<String> itemReader() {
        return new ListItemReader<>(List.of(
                "row-1",
                "row-2",
                "row-3",
                "row-4",
                "row-5",
                "row-6",
                "row-7",
                "row-8",
                "row-9",
                "row-10"
        ));
    }

    @Bean
    public ItemProcessor<String, String> itemProcessor() {
        return item -> {
            System.out.println("PROCESS : " + item);
            return item.toUpperCase();
        };
    }

    @Bean
    public ItemWriter<String> itemWriter() {
        return items -> {
            System.out.println("WRITE CHUNK START");
            items.forEach(item -> System.out.println("WRITE : " + item));
            System.out.println("WRITE CHUNK END");
        };
    }
}
