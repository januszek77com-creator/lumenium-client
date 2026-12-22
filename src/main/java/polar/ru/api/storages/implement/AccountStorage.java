package polar.ru.api.storages.implement;

import java.util.ArrayList;
import java.util.List;
import polar.ru.polar;

public class AccountStorage {
   private final List<String> accounts = new ArrayList<>();
   private String selected = "";

   public void add(String account) {
      String name = account.trim();
      if (!name.isEmpty() && !this.accounts.stream().anyMatch(existing -> existing.equalsIgnoreCase(name))) {
         this.accounts.add(name);
         this.save();
      }
   }

   public void remove(String account) {
      this.accounts.remove(account);
      if (this.selected.equalsIgnoreCase(account)) {
         this.selected = "";
      }

      this.save();
   }

   public void clear() {
      this.accounts.clear();
      this.selected = "";
      this.save();
   }

   public boolean isAccount(String account) {
      return this.accounts.contains(account);
   }

   public boolean select(String account) {
      String name = account.trim();
      if (name.isEmpty()) {
         return false;
      }

      this.selected = name;
      this.save();
      return true;
   }

   public String getSelected() {
      return this.selected;
   }

   public List<String> getAccounts() {
      return this.accounts;
   }

   public void setAccountsSilently(List<String> list) {
      this.accounts.clear();
      this.accounts.addAll(list);
   }

   public void setSelectedSilently(String name) {
      this.selected = name == null ? "" : name;
   }

   private void save() {
      try {
         polar.INSTANCE.configStorage.saveGlobals();
      } catch (Exception var2) {
      }
   }
}
