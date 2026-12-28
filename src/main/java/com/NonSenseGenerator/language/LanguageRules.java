package com.NonSenseGenerator.language;

import com.NonSenseGenerator.model.Gender;
import com.NonSenseGenerator.model.Language;
import com.NonSenseGenerator.model.Token;

import java.util.List;

/** The spelling and grammar of one language, as far as the generators and the word game need it. */
public interface LanguageRules {

    Language language();

    /** All forms of a noun, made from its singular. */
    Noun noun(String singular, Gender gender);

    /** All forms of an adjective, made from its base form. */
    Adjective adjective(String base);

    /** The forms of a verb, made from its infinitive. Anything else is returned unchanged in every form. */
    Verb verb(String infinitive);

    /** Writes, for example, "an angry cat" or "il gatto nero". */
    String nounPhrase(Determiner determiner, Noun noun, boolean plural, List<Adjective> adjectives);

    /**
     * Changes an article so that it fits the next word: "a" + "apple" gives "an".
     *
     * @param gender gender of the noun, or null to keep the one the article has
     * @return the article to use, or the word unchanged if it is not an article
     */
    String fitArticle(String article, String nextWord, Gender gender);

    /** Whether this preposition can be put in front of any noun phrase. */
    boolean isUsablePreposition(String word);

    /** Words such as "can" or "not", which have a role in the grammar but make no sense elsewhere. */
    boolean isFunctionWord(Token token);

    /** Message codes that describe the form of a word, for example "word.noun" and "form.plural". */
    List<String> describe(Token token);

    String and();

    String that();
}
