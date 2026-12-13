package kz.spring.payment_service.service;
import kz.spring.payment_service.domain.*;
import kz.spring.payment_service.storage.PaymentStorage;
import kz.spring.payment_service.exception.PaymentNotFoundException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Service;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.boot.ApplicationRunner;
@Service
public class PaymentService implements ApplicationRunner {
    private final PaymentStorage storage;
    private final AtomicLong ids = new AtomicLong(3000);
    public PaymentService(PaymentStorage storage) { this.storage=storage; }
    @Override public void run(org.springframework.boot.ApplicationArguments args) {
        for(long i=1;i<=3000;i++) storage.save(Payment.migrate(i,"Айгерим Кельдиярова",new BigDecimal("5000"),PaymentStatus.SUCCESS,LocalDateTime.of(2026,12,10,14,30),i%2==1?"user1":"user2"));
    }
    private boolean admin(Authentication a) { return a.getAuthorities().stream().anyMatch(x -> x.getAuthority().equals("ROLE_ADMIN")); }
    public Payment get(long id, Authentication a) {
        Payment p=storage.get(id);
        if(!admin(a) && (p==null || !p.owner().equals(a.getName()))) throw new AccessDeniedException("Forbidden");
        if(p==null) throw new PaymentNotFoundException(id); return p;
    }
    public List<Payment> list(Authentication a,int page,int size) { return storage.page(a.getName(),admin(a),page,size); }
    public Payment create(String first,String last,BigDecimal amount,Authentication a) {
        Payment p=new Payment(ids.incrementAndGet(),first.strip(),last.strip(),amount,PaymentStatus.PENDING,LocalDateTime.now(),null,a.getName()); storage.save(p);return p;
    }
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
    public void delete(long id) { if(storage.get(id)==null) throw new PaymentNotFoundException(id);storage.delete(id); }
}
