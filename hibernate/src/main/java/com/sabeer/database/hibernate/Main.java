package com.sabeer.database.hibernate;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.math.BigDecimal;

public class Main {
    public static void main(String[] args) {
        int module = args.length == 0 ? 1 : Integer.parseInt(args[0]);
        try (SessionFactory factory = HibernateConfig.createSessionFactory()) {
            switch (module) {
                case 1 -> crud(factory);
                case 2 -> lifecycle(factory);
                case 3 -> flushAndRollback(factory);
                default -> throw new IllegalArgumentException("Choose module 1, 2, or 3.");
            }
        }
    }

    private static void crud(SessionFactory factory) {
        Long id;
        try (Session session = factory.openSession()) {
            Transaction tx = session.beginTransaction();
            Booking booking = new Booking("Hibernate Demo", new BigDecimal("125.00"));
            session.persist(booking);
            tx.commit();
            id = booking.getId();
            System.out.println("Inserted booking: " + id);
        }

        try (Session session = factory.openSession()) {
            Transaction tx = session.beginTransaction();
            Booking found = session.find(Booking.class, id);
            System.out.println("Found: " + found.getCustomerName() + " / " + found.getAmount());
            found.setAmount(new BigDecimal("150.00")); // managed update: dirty checking
            tx.commit();
        }

        try (Session session = factory.openSession()) {
            Transaction tx = session.beginTransaction();
            Booking found = session.find(Booking.class, id);
            session.remove(found);
            tx.commit();
            System.out.println("Deleted demo booking: " + id);
        }
    }

    private static void lifecycle(SessionFactory factory) {
        Long id;
        try (Session session = factory.openSession()) {
            Transaction tx = session.beginTransaction();
            Booking created = new Booking("Lifecycle Demo", new BigDecimal("333.00"));
            session.persist(created);
            session.flush();
            id = created.getId();

            Booking first = session.find(Booking.class, id);
            Booking second = session.find(Booking.class, id);
            System.out.println("Same managed instance? " + (first == second));

            session.detach(first);
            first.setAmount(new BigDecimal("444.00")); // detached: not tracked
            Booking managedCopy = (Booking) session.merge(first); // state is copied
            System.out.println("merge returned same object? " + (first == managedCopy));
            tx.commit();
        }
        try (Session session = factory.openSession()) {
            Transaction tx = session.beginTransaction();
            session.remove(session.find(Booking.class, id));
            tx.commit();
            System.out.println("Cleaned up lifecycle demo booking: " + id);
        }
    }

    private static void flushAndRollback(SessionFactory factory) {
        try (Session session = factory.openSession()) {
            Transaction tx = session.beginTransaction();
            Booking booking = new Booking("Rollback Demo", new BigDecimal("125.00"));
            session.persist(booking);
            session.flush(); // INSERT executes inside this transaction
            booking.setAmount(new BigDecimal("150.00"));
            session.flush(); // UPDATE executes; transaction is still open
            tx.rollback(); // both flushed operations are rolled back
            System.out.println("Rolled back demo insert and update");
        }
    }
}