package sk.upjs.nosql.mongorepository;

import org.bson.Document;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import javax.naming.Context;
import java.util.List;

@Service
public class IndexService {

    public final MongoTemplate mongoTemplate;


    public IndexService(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    public void vytvorIndex() {
        Index inx = new Index().on("studium.studijnyProgram.skratka", Sort.Direction.ASC);
        mongoTemplate.indexOps("studenti").createIndex(inx);
    }

    public long zmerajCasDopytu(String program) {
        Query query = new Query(Criteria.where("studium.studijnyProgram.skratka").is(program));

        long start = System.nanoTime();
        List<Document> vysledky = mongoTemplate.find(query, Document.class, "studenti");
        long koniec = System.nanoTime();

        long casMs = (koniec - start) / 1_000_000;
        System.out.println("Počet výsledkov: " + vysledky.size() + ", čas: " + casMs + " ms");
        return casMs;
    }

    public void porovnaj(String program) {
        System.out.println("Dopyt PRED vytvorením indexu");
        long casBezIndexu = zmerajCasDopytu(program);

        vytvorIndex();

        System.out.println("Dopyt PO vytvorení indexu");
        long casSIndexom = zmerajCasDopytu(program);

        System.out.println("Bez indexu: " + casBezIndexu + " ms, s indexom: " + casSIndexom + " ms");
    }

    public void vymazIndex(){
        boolean indexExistuje = false;
        for (Document index : mongoTemplate.getCollection("studenti").listIndexes()) {
            if ("studium.studijnyProgram.skratka_1".equals(index.getString("name"))) {
                indexExistuje = true;
                break;
            }
        }

        if (indexExistuje) {
            mongoTemplate.getCollection("studenti").dropIndex("studium.studijnyProgram.skratka_1");
            System.out.println("Index bol vymazaný.");
        } else {
            System.out.println("Index neexistuje, nie je čo mazať.");
        }
    }

}
