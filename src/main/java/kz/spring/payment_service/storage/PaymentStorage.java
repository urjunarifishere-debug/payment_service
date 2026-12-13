package kz.spring.payment_service.storage;
import kz.spring.payment_service.domain.Payment;
import java.util.*;
import java.util.concurrent.*;
import org.springframework.stereotype.Repository;
import org.springframework.beans.factory.annotation.Value;
@Repository
public class PaymentStorage {
    private final ConcurrentSkipListMap<Long, Payment> all = new ConcurrentSkipListMap<>();
    private final ConcurrentHashMap<String, ConcurrentSkipListMap<Long, Payment>> byOwner = new ConcurrentHashMap<>();
    private final boolean indexed;
    public PaymentStorage(@Value("${payments.indexed:true}") boolean indexed) { this.indexed=indexed; }
    public synchronized void save(Payment p) { all.put(p.id(),p); byOwner.computeIfAbsent(p.owner(), k -> new ConcurrentSkipListMap<>()).put(p.id(),p); }
    public Payment get(long id) { return all.get(id); }
    public synchronized void delete(long id) { Payment p=all.remove(id); if(p!=null) byOwner.get(p.owner()).remove(id); }
    public List<Payment> page(String owner, boolean admin, int page, int size) {
        if(admin) return all.values().stream().skip((long)page*size).limit(size).toList();
        if(indexed) return byOwner.getOrDefault(owner,new ConcurrentSkipListMap<>()).values().stream().skip((long)page*size).limit(size).toList();
        return all.values().stream().filter(p -> p.owner().equals(owner)).toList().stream().skip((long)page*size).limit(size).toList();
    }
}
