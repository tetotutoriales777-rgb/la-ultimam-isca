package com.cynthistuff.crafting;

import com.cynthistuff.CynthiStuff;
import com.cynthistuff.potion.PotionType;
import com.cynthistuff.potion.Potions;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ShapedRecipe;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** Crafteos propios de las pociones. */
public final class SpecialRecipes {

    /** Una receta de 3x3. grid son las 9 casillas, de izquierda a derecha y de arriba abajo. */
    public record Special(NamespacedKey key, String name, Material[] grid, Supplier<ItemStack> result,
                          List<String> description) {
    }

    private final CynthiStuff plugin;
    private final List<Special> recipes = new ArrayList<>();

    public SpecialRecipes(CynthiStuff plugin, Potions potions) {
        this.plugin = plugin;
        Material amethyst = Material.AMETHYST_BLOCK;
        Material goldenApple = Material.GOLDEN_APPLE;
        Material echo = Material.ECHO_SHARD;
        Material membrane = Material.PHANTOM_MEMBRANE;
        Material rod = Material.LIGHTNING_ROD;
        Material diamond = Material.DIAMOND;
        Material bottle = Material.GLASS_BOTTLE;

        recipes.add(potionRecipe("pocion_tranquilidad", PotionType.TRANQUILITY, potions,
                new Material[] {
                        amethyst, goldenApple, amethyst,
                        echo, bottle, echo,
                        amethyst, goldenApple, amethyst},
                List.of("Al beberla no aparecen monstruos", "nuevos cerca de ti.")));
        recipes.add(potionRecipe("pocion_fantasmas", PotionType.PHANTOM, potions,
                new Material[] {
                        membrane, rod, membrane,
                        diamond, bottle, diamond,
                        membrane, rod, membrane},
                List.of("Al beberla no aparecen phantoms y", "un rayo elimina a los cercanos.")));
    }

    private Special potionRecipe(String key, PotionType type, Potions potions, Material[] grid,
                                 List<String> description) {
        return new Special(new NamespacedKey(plugin, key), type.displayName(), grid,
                () -> potions.create(type), description);
    }

    /** Registra las recetas (o las quita si la funcion esta desactivada). */
    public void register() {
        unregister();
        if (!plugin.featureEnabled("crafteos")) {
            return;
        }
        for (Special special : recipes) {
            ShapedRecipe recipe = new ShapedRecipe(special.key(), special.result().get());
            recipe.shape("abc", "def", "ghi");
            for (int i = 0; i < 9; i++) {
                recipe.setIngredient((char) ('a' + i), new RecipeChoice.MaterialChoice(special.grid()[i]));
            }
            plugin.getServer().addRecipe(recipe);
        }
    }

    public void unregister() {
        recipes.forEach(special -> plugin.getServer().removeRecipe(special.key()));
    }

    public List<Special> recipes() {
        return recipes;
    }
}
