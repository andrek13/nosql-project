package sk.upjs.nosql.mongorepository;

import lombok.*;
import nosql.aislike.entity.StudijnyProgram;
import nosql.aislike.entity.Studium;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class StudiumMongo {
    private Long id;
    private LocalDate zaciatokStudia;
    private LocalDate koniecStudia;
    private StudijnyProgram studijnyProgram;

    public static StudiumMongo fromStudium(Studium studium) {
        StudiumMongo studiumMongo = new StudiumMongo();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d.M.yyyy");

        studiumMongo.setId(studium.getId());
        if (studium.getZaciatokStudia() == null || studium.getZaciatokStudia().isBlank()) {
            studiumMongo.setZaciatokStudia(null);
        } else {
            studiumMongo.setZaciatokStudia(LocalDate.parse(studium.getZaciatokStudia(), formatter));
        }

        if (studium.getKoniecStudia() == null || studium.getKoniecStudia().isBlank()) {
            studiumMongo.setKoniecStudia(null);
        } else {
            studiumMongo.setKoniecStudia(LocalDate.parse(studium.getKoniecStudia(), formatter));
        }

        studiumMongo.setStudijnyProgram(studium.getStudijnyProgram());

        return studiumMongo;

    }
}
