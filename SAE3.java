import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;



public class SAE3 {
    public static void main(String[] args) {
        String jsonString1 = "{\"prénom\":\"José\",\"nom\":\"Mourinho\",\"Age\":\"59\",\"Surnom\":\"The Special One\"}";
        String jsonString2 = "{\"prénom\":\"Georges\",\"nom\":\"Benson\",\"adresse\":{\"rue\":\"120 rue Paul Armangot\",\"ville\":\"Vitry_sur_Seine\",\"codePostal\":\"94400\",\"pays\":\"France\"},\"mails\":[\"benson@upec.fr\",\"georgesbenson@gmail.com\"]}";

        Gson gson = new Gson();

        // PARSING DU PREMIER jsonString1
        JsonObject jsonObject1 = null;
        try {
            
            jsonObject1 = gson.fromJson(jsonString1, JsonObject.class) ;
        } catch (JsonSyntaxException e) {
            System.err.println("Erreur de syntaxe dans jsonString1. Veuillez corriger : " + e.getMessage());
        }

        // PARSING DU DEUXIEME jsonString2
        JsonObject jsonObject2 = null;
        try {
            jsonObject2 = gson.fromJson(jsonString2, JsonObject.class) ;
        } catch (JsonSyntaxException e) {
            System.err.println("Erreur de syntaxe dans jsonString2. Veuillez corriger : " + e.getMessage());
        }

        if (jsonObject1 != null) {
            String prenom1 = jsonObject1.get("prénom").getAsString();
            String nom1 = jsonObject1.get("nom").getAsString();
            String age1 = jsonObject1.get("Age").getAsString();
            String surnom1 = jsonObject1.get("Surnom").getAsString();

            System.out.println("Premier objet JSON : " + prenom1 + " " + nom1);
            System.out.println("Deuxième objet JSON : " + " Surnom: " + " " + surnom1 + " " + " Age: " + age1);
        }

        if (jsonObject2 != null) {
            String prenom2 = jsonObject2.get("prénom").getAsString();
            String nom2 = jsonObject2.get("nom").getAsString();

            System.out.println("Troisième objet JSON : " + prenom2 + " " + nom2);
        }
    }
}
