// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import android.app.Application;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(application = Application.class, sdk = 35)
public class WebRecipeParserJsonLdTest {

    @Test
    public void parseHtml_validJsonLdRecipe_extractsIngredientsAndInstructions() {
        String html = "<html><head><script type=\"application/ld+json\">" +
                "{" +
                "  \"@context\": \"https://schema.org\"," +
                "  \"@type\": \"Recipe\"," +
                "  \"name\": \"Paneer Butter Masala\"," +
                "  \"recipeIngredient\": [\"Paneer\", \"Butter\", \"Tomatoes\"]," +
                "  \"recipeInstructions\": [\"Prepare the gravy\", \"Add paneer\", \"Cook for 10 minutes\"]" +
                "}" +
                "</script></head><body></body></html>";

        WebRecipeParserUtil.ParsedWebRecipe parsed = WebRecipeParserUtil.parseHtml(html);

        assertEquals("Paneer Butter Masala", parsed.name);
        assertEquals("Paneer\nButter\nTomatoes", parsed.ingredients);
        assertEquals("1. Prepare the gravy\n2. Add paneer\n3. Cook for 10 minutes", parsed.instructions);
        assertTrue(parsed.hasRichDetails);
    }

    @Test
    public void parseHtml_missingRecipeIngredient_handlesGracefully() {
        String html = "<html><head><script type=\"application/ld+json\">" +
                "{" +
                "  \"@context\": \"https://schema.org\"," +
                "  \"@graph\": [{" +
                "    \"@type\": \"Recipe\"," +
                "    \"name\": \"Dal Tadka\"," +
                "    \"recipeInstructions\": [{ \"@type\": \"HowToStep\", \"text\": \"Boil dal\" }]" +
                "  }]" +
                "}" +
                "</script></head><body></body></html>";

        WebRecipeParserUtil.ParsedWebRecipe parsed = WebRecipeParserUtil.parseHtml(html);

        assertEquals("Dal Tadka", parsed.name);
        assertEquals("", parsed.ingredients);
        assertEquals("1. Boil dal", parsed.instructions);
        assertTrue(parsed.hasRichDetails);
    }

    @Test
    public void parseHtml_missingRecipeInstructions_handlesGracefully() {
        String html = "<html><head><script type=\"application/ld+json\">" +
                "{" +
                "  \"@context\": \"https://schema.org\"," +
                "  \"@graph\": [{" +
                "    \"@type\": \"Recipe\"," +
                "    \"name\": \"Chana Masala\"," +
                "    \"recipeIngredient\": [\"Chickpeas\", null, \"Tomatoes\"]" +
                "  }]" +
                "}" +
                "</script></head><body></body></html>";

        WebRecipeParserUtil.ParsedWebRecipe parsed = WebRecipeParserUtil.parseHtml(html);

        assertEquals("Chana Masala", parsed.name);
        assertEquals("Chickpeas\nTomatoes", parsed.ingredients);
        assertEquals("", parsed.instructions);
        assertTrue(parsed.hasRichDetails);
    }

    @Test
    public void parseHtml_missingBothIngredientsAndInstructions_handlesGracefully() {
        String html = "<html><head><script type=\"application/ld+json\">" +
                "{ \"@context\": \"https://schema.org\", \"@type\": \"Recipe\", \"name\": \"Paneer Butter Masala\" }" +
                "</script></head><body></body></html>";

        WebRecipeParserUtil.ParsedWebRecipe parsed = WebRecipeParserUtil.parseHtml(html);

        assertEquals("Paneer Butter Masala", parsed.name);
        assertEquals("", parsed.ingredients);
        assertEquals("", parsed.instructions);
        assertFalse(parsed.hasRichDetails);
    }

    @Test
    public void parseHtml_explicitNullNestedFields_handlesGracefully() {
        String html = "<html><head><script type=\"application/ld+json\">" +
                "{" +
                "  \"@context\": \"https://schema.org\"," +
                "  \"@type\": \"Recipe\"," +
                "  \"name\": \"Upma\"," +
                "  \"recipeIngredient\": null," +
                "  \"recipeInstructions\": [" +
                "    { \"@type\": \"HowToStep\", \"text\": null, \"name\": \"Roast rava\" }," +
                "    { \"@type\": \"HowToSection\", \"itemListElement\": null, \"text\": \"Add water\" }" +
                "  ]," +
                "  \"nutrition\": null" +
                "}" +
                "</script></head><body></body></html>";

        WebRecipeParserUtil.ParsedWebRecipe parsed = WebRecipeParserUtil.parseHtml(html);

        assertEquals("Upma", parsed.name);
        assertEquals("", parsed.ingredients);
        assertEquals("1. Roast rava\n2. Add water", parsed.instructions);
        assertEquals("", parsed.calories);
        assertTrue(parsed.hasRichDetails);
    }
}
