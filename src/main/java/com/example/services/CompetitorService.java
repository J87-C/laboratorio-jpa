package com.example.services;

import com.example.PersistenceManager;
import com.example.models.Competitor;
import java.util.List;
import javax.annotation.PostConstruct;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import org.json.JSONObject;

@Path("/competitors")
public class CompetitorService {

    @PersistenceContext(unitName = "CompetitorsPU")
    EntityManager entityManager;

    @PostConstruct
    public void init() {
        try {
            entityManager = PersistenceManager.getInstance()
                    .getEntityManagerFactory()
                    .createEntityManager();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // GET - consultar todos
    @GET
    @Path("/get")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAll() {
        Query q = entityManager.createQuery(
                "select u from Competitor u order by u.surname ASC");
        List<Competitor> competitors = q.getResultList();
        return Response.status(200)
                .header("Access-Control-Allow-Origin", "*")
                .entity(competitors).build();
    }

    // POST - insertar
    @POST
    @Path("/add")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response createCompetitor(Competitor competitor) {
        JSONObject rta = new JSONObject();
        try {
            entityManager.getTransaction().begin();
            entityManager.persist(competitor);
            entityManager.getTransaction().commit();
            entityManager.refresh(competitor);
            rta.put("competitor_id", competitor.getId());
        } catch (Throwable t) {
            t.printStackTrace();
            if (entityManager.getTransaction().isActive()) {
                entityManager.getTransaction().rollback();
            }
        } finally {
            entityManager.clear();
            entityManager.close();
        }
        return Response.status(200)
                .header("Access-Control-Allow-Origin", "*")
                .entity(rta.toString()).build();
    }

    // POST - login (Actividad)
    @POST
    @Path("/login")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response login(Competitor dto) {
        Query q = entityManager.createQuery(
                "select c from Competitor c where c.email = :email and c.password = :password");
        q.setParameter("email", dto.getEmail());
        q.setParameter("password", dto.getPassword());

        List<Competitor> result = q.getResultList();
        if (!result.isEmpty()) {
            return Response.status(200)
                    .header("Access-Control-Allow-Origin", "*")
                    .entity(result.get(0)).build();
        } else {
            throw new NotAuthorizedException("Credenciales inválidas");
        }
    }
}