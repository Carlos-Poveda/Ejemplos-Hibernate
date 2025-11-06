package org.example;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.hibernate.query.Query;

import java.util.List;

public class Main {
    static void main() {
        var hib = new Configuration().configure();
        SessionFactory factory = hib.buildSessionFactory();

        factory.inSession(session -> {
            List<Game> games = session.createQuery("from Game").list();
            games.forEach(System.out::println);
        });


        // SAVE

        Game game = new Game();
        game.setTitle("prueba");
        game.setPlatform("Platform 1");
        game.setDescripcion("Si");
        game.setYear(2018);

        try (Session session = factory.openSession()) {
            session.beginTransaction();
            session.persist(game);
            // Aquí puede haber un rollback
            session.getTransaction().commit();
        }

        // Del tirón pero no permite rollback
        factory.inTransaction(session -> {
            session.persist(game);
        });

        // SELECT
        try (Session session = factory.openSession()) {
            Query query = session.createQuery("from Game");
            List<Game> games = query.list();
            games.forEach(System.out::println);
        }

        // SELECT con WHERE
        try (Session session = factory.openSession()) {
            System.out.println(session.find(Game.class, 5));
        }

        // UPDATE
        try (Session session = factory.openSession()) {
            session.beginTransaction();
            Game game1 = session.find(Game.class, 5);
            System.out.println(game1);
            game1.setTitle("el mejor juego del mundo");
            session.getTransaction().commit();
            System.out.println(game1);
        }

        // DELETE

        try (Session session = factory.openSession()) {
            session.beginTransaction();
            Game game2 = session.find(Game.class, 44);
            session.remove(game2);
        }

        factory.inTransaction(session -> {
            Game g = session.find(Game.class, 45);
            session.remove(g);
        });






        factory.inSession(session -> {
            Query<Game> query = session.createQuery("from Game where year = :year");
            query.setParameter("year", 2018);
            List<Game> games = query.getResultList();
            games.forEach(System.out::println);
        });
    }
}
