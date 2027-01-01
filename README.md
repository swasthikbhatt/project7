# 𝐩𝐫𝐨𝐣𝐞𝐜𝐭𝟕  

# stateless Basic Auth

## Generate secret pepper
(base) swasthikbhat@Swasthiks-MacBook-Air project7 % openssl rand -base64 32  
i1gzps5AeE/yl94DktPk5+ucww6YkqDgtcg9tHzP7sM=  

## Add environment variable
PASSWORD_PEPPER=i1gzps5AeE/yl94DktPk5+ucww6YkqDgtcg9tHzP7sM=;ADMIN_USERNAME=swasthik;ADMIN_PASSWORD=puttu@123