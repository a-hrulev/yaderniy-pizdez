// Yaderniy Pizdez: crafting-table recipes that collided with HBM (CraftTweaker; the server sends its scripts to
// joining clients). Minecraft uses the first matching recipe, so of two identical recipes only one can ever be made.
// Railcraft's steel tools and armor are switched off in config/railcraft/items.cfg (they hid HBM's steel tools).
// Checked by CI: tools/recipe_conflicts.py fails if an HBM item can't be crafted.
//
// Рецепты, совпадавшие с HBM: из двух одинаковых рецептов работает только первый. Стальные инструменты и броня
// Railcraft отключены в config/railcraft/items.cfg (они перекрывали стальные инструменты HBM).

// Railcraft turbine blade: was 3 steel ingots in a column = HBM's steel beam (the beam won). Now 3 steel plates.
// Лопатка турбины Railcraft: было 3 стальных слитка столбиком = стальная балка HBM. Теперь 3 стальные пластины.
recipes.remove(<Railcraft:part.turbine.blade>);
recipes.addShaped(<Railcraft:part.turbine.blade>, [[<ore:plateSteel>], [<ore:plateSteel>], [<ore:plateSteel>]]);

// Railcraft golden ticket: was paper + gold nugget = HBM's Tem flakes (the flakes won). Now paper + 2 gold nuggets.
// Золотой билет Railcraft: было бумага + золотой самородок = хлопья Тем HBM. Теперь бумага + 2 золотых самородка.
recipes.remove(<Railcraft:routing.ticket.gold>);
recipes.addShapeless(<Railcraft:routing.ticket.gold>, [<minecraft:paper>, <ore:nuggetGold>, <ore:nuggetGold>]);
