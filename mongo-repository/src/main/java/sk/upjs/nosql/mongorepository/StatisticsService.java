package sk.upjs.nosql.mongorepository;

import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.bson.Document;
import org.springframework.stereotype.Service;

import java.util.List;

import static org.springframework.data.mongodb.core.aggregation.Aggregation.*;

@Service
public class StatisticsService {

    private final MongoTemplate mongoTemplate;

    public StatisticsService(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    public List<Document> getPoctyStudentovPodlaRokaAProgramu() {
        Aggregation aggregation = newAggregation(

                unwind("studium"),


                context -> new Document("$project", new Document()
                        .append("program", "$studium.studijnyProgram.skratka")
                        .append("roky", new Document("$range", List.of(
                                new Document("$year", "$studium.zaciatokStudia"),
                                new Document("$add", List.of(
                                        new Document("$year", new Document("$ifNull",
                                                List.of("$studium.koniecStudia", "$$NOW"))),
                                        1))
                        )))
                ),


                unwind("roky"),


                context -> new Document("$group", new Document()
                        .append("_id", new Document("rok", "$roky").append("program", "$program"))
                        .append("pocet", new Document("$sum", 1))
                ),

                // 5. preformátovať výstup
                context -> new Document("$project", new Document()
                        .append("_id", 0)
                        .append("rok", "$_id.rok")
                        .append("studijnyProgram", "$_id.program")
                        .append("pocet", 1)
                ),

                sort(org.springframework.data.domain.Sort.Direction.ASC, "rok", "studijnyProgram")
        );

        AggregationResults<Document> vysledky =
                mongoTemplate.aggregate(aggregation, "studenti", Document.class);

        return vysledky.getMappedResults();
    }

}
