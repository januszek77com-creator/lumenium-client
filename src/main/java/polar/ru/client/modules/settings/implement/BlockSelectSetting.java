package polar.ru.client.modules.settings.implement;

import java.util.LinkedHashSet;
import java.util.Set;
import net.minecraft.class_2248;
import net.minecraft.class_7923;
import polar.ru.client.modules.settings.Setting;

public class BlockSelectSetting extends Setting {
   private final Set<String> selected = new LinkedHashSet<>();

   public BlockSelectSetting(String name) {
      super(name);
   }

   public BlockSelectSetting(String name, String... defaultIds) {
      super(name);
      if (defaultIds != null) {
         for (String id : defaultIds) {
            if (id != null && !id.isBlank()) {
               this.selected.add(id);
            }
         }
      }
   }

   private static final java.util.Map<class_2248, String> ID_CACHE = new java.util.concurrent.ConcurrentHashMap<>();

   // Id bloku nie zmienia sie w trakcie gry, wiec nie tworzymy napisu za kazdym razem
   private boolean emptyIsNone;

   public BlockSelectSetting emptyMeansNone() {
      this.emptyIsNone = true;
      return this;
   }

   public boolean isEmptyMeaningNone() {
      return this.emptyIsNone;
   }

   public static String idOf(class_2248 block) {
      String id = ID_CACHE.get(block);
      if (id == null) {
         id = class_7923.field_41175.method_10221(block).toString();
         ID_CACHE.put(block, id);
      }

      return id;
   }

   public Set<String> getSelected() {
      return this.selected;
   }

   public void setSelected(Set<String> ids) {
      this.selected.clear();
      if (ids != null) {
         for (String id : ids) {
            if (id != null && !id.isBlank()) {
               this.selected.add(id);
            }
         }
      }
   }

   public boolean isSelected(class_2248 block) {
      return this.selected.contains(idOf(block));
   }

   public void toggle(class_2248 block) {
      String id = idOf(block);
      if (!this.selected.remove(id)) {
         this.selected.add(id);
      }
   }

   public void clear() {
      this.selected.clear();
   }

   public void selectAll() {
      this.selected.clear();

      for (class_2248 block : class_7923.field_41175) {
         this.selected.add(idOf(block));
      }
   }

   public boolean isEmpty() {
      return this.selected.isEmpty();
   }

   public int size() {
      return this.selected.size();
   }

   public boolean allows(class_2248 block) {
      return this.isEmpty() || this.selected.contains(idOf(block));
   }

   public boolean denies(class_2248 block) {
      return !this.allows(block);
   }
}
