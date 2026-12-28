package com.NonSenseGenerator.language;

import com.NonSenseGenerator.model.Gender;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ItalianRulesTest {

    private final ItalianRules rules = new ItalianRules();

    @ParameterizedTest
    @CsvSource({"gatto,il gatto,i gatti", "zaino,lo zaino,gli zaini", "amico,l'amico,gli amici",
            "scoiattolo,lo scoiattolo,gli scoiattoli", "ragazza,la ragazza,le ragazze", "isola,l'isola,le isole",
            "problema,il problema,i problemi", "amica,l'amica,le amiche", "lago,il lago,i laghi",
            "arancia,l'arancia,le arance", "ciliegia,la ciliegia,le ciliegie", "specchio,lo specchio,gli specchi",
            "città,la città,le città", "uomo,l'uomo,gli uomini", "stazione,la stazione,le stazioni",
            "bar,il bar,i bar", "gnomo,lo gnomo,gli gnomi", "strega,la strega,le streghe"})
    void articleAndPlural(String noun, String singular, String plural) {
        Noun forms = rules.noun(noun, null);
        assertThat(rules.nounPhrase(Determiner.THE, forms, false, List.of())).isEqualTo(singular);
        assertThat(rules.nounPhrase(Determiner.THE, forms, true, List.of())).isEqualTo(plural);
    }

    @ParameterizedTest
    @CsvSource({"mangiare,mangia,mangiano", "correre,corre,corrono", "dormire,dorme,dormono",
            "finire,finisce,finiscono", "essere,è,sono", "comporre,compone,compongono", "prevenire,previene,prevengono",
            "lavarsi,lava,lavano", "cercare,cerca,cercano", "tradurre,traduce,traducono"})
    void present(String infinitive, String singular, String plural) {
        Verb verb = rules.verb(infinitive);
        assertThat(verb.singular()).isEqualTo(singular);
        assertThat(verb.plural()).isEqualTo(plural);
    }

    @ParameterizedTest
    @CsvSource({"nero,nero,nera,neri,nere", "grande,grande,grande,grandi,grandi", "magico,magico,magica,magici,magiche",
            "bianco,bianco,bianca,bianchi,bianche", "vecchio,vecchio,vecchia,vecchi,vecchie", "blu,blu,blu,blu,blu"})
    void adjective(String base, String m, String f, String mp, String fp) {
        assertThat(rules.adjective(base)).isEqualTo(new Adjective(m, f, mp, fp));
    }

    @ParameterizedTest
    @CsvSource(quoteCharacter = '"', value = {"il,zaino,lo", "l',cane,il", "La,isola,L'", "un,scoiattolo,uno",
            "un',torta,una", "una,amica,un'", "nel,zaino,nello", "dell',cane,del", "i,zaini,gli", "sulla,isola,sull'",
            "quel,amico,quell'", "gli,cani,i", "gatto,zaino,gatto"})
    void fitArticle(String article, String next, String expected) {
        assertThat(rules.fitArticle(article, next, null)).isEqualTo(expected);
    }

    @Test
    void anElidedArticleKeepsTheGenderOfTheNoun() {
        assertThat(rules.fitArticle("l'", "torta", Gender.FEMININE)).isEqualTo("la");
        assertThat(rules.fitArticle("all'", "torta", Gender.FEMININE)).isEqualTo("alla");
    }

    @Test
    void adjectivesFollowAndAgree() {
        assertThat(rules.nounPhrase(Determiner.THAT, rules.noun("strega", null), false,
                List.of(rules.adjective("antico"), rules.adjective("feroce")))).isEqualTo("quella strega antica e feroce");
    }
}
