<?xml version="1.0" encoding="UTF-8"?>

<xsl:stylesheet version="1.0"
                xmlns:xsl="http://www.w3.org/1999/XSL/Transform">

    <xsl:output method="html"
                encoding="UTF-8"
                indent="yes"/>

    <xsl:template match="/">

        <html lang="ru">
            <head>
                <meta charset="UTF-8"/>
                <title>Туристические маршруты - REST API</title>

                <style>
                    * {
                    box-sizing: border-box;
                    }

                    body {
                    margin: 0;
                    font-family: Arial, sans-serif;
                    background: #f5f5f5;
                    color: #333;
                    }

                    header {
                    background: #3CB371;
                    color: white;
                    padding: 22px 35px;
                    text-align: center;
                    }

                    header h1 {
                    margin: 0;
                    font-size: 26px;
                    }

                    nav {
                    margin-top: 16px;
                    display: flex;
                    flex-wrap: wrap;
                    justify-content: center;
                    gap: 12px;
                    }

                    nav a {
                    color: white;
                    text-decoration: none;
                    padding: 8px 14px;
                    border: 1px solid white;
                    border-radius: 5px;
                    }

                    nav a:hover {
                    background: #2E8B57;
                    }

                    main {
                    max-width: 1250px;
                    margin: 30px auto;
                    padding: 0 20px;
                    }

                    .card {
                    background: white;
                    border-radius: 8px;
                    padding: 25px;
                    box-shadow: 0 2px 8px
                    rgba(0, 0, 0, 0.1);
                    }

                    h2 {
                    color: #2E8B57;
                    margin-top: 0;
                    }

                    .info {
                    margin-bottom: 20px;
                    color: #666;
                    }

                    .table-container {
                    overflow-x: auto;
                    }

                    table {
                    width: 100%;
                    border-collapse: collapse;
                    }

                    th {
                    background: #3CB371;
                    color: white;
                    text-align: left;
                    padding: 14px;
                    }

                    td {
                    padding: 14px;
                    border-bottom: 1px solid #ddd;
                    vertical-align: top;
                    }

                    tr:hover {
                    background: #f0fff4;
                    }

                    .button {
                    display: inline-block;
                    padding: 8px 12px;
                    background: #2E8B57;
                    color: white;
                    text-decoration: none;
                    border-radius: 5px;
                    margin: 3px;
                    white-space: nowrap;
                    }

                    .button:hover {
                    background: #246b43;
                    }

                    .button-secondary {
                    background: #3CB371;
                    }

                    .duration {
                    font-weight: bold;
                    color: #2E8B57;
                    }

                    .empty {
                    padding: 20px;
                    text-align: center;
                    color: #777;
                    }

                    footer {
                    margin: 30px 0;
                    text-align: center;
                    color: #888;
                    font-size: 13px;
                    }
                </style>
            </head>

            <body>

                <header>
                    <h1>TouristRouteApp - REST API</h1>

                    <nav>
                        <a href="/">Главная</a>
                        <a href="/places">Управление местами</a>
                        <a href="/routes">Управление маршрутами</a>
                        <a href="/api/places/xml">REST: места</a>
                        <a href="/api/routes/xml">REST: маршруты</a>
                    </nav>
                </header>

                <main>

                    <div class="card">

                        <h2>Туристические маршруты</h2>

                        <p>
                            Всего маршрутов:
                            <strong>
                                <xsl:value-of
                                        select="count(/List/item | /Route)"/>
                            </strong>
                        </p>

                        <div class="table-container">

                            <table>
                                <thead>
                                    <tr>
                                        <th>ID</th>
                                        <th>Название</th>
                                        <th>Описание</th>
                                        <th>Продолжительность</th>
                                        <th>Действия</th>
                                    </tr>
                                </thead>

                                <tbody>

                                    <xsl:for-each
                                            select="/List/item | /Route">

                                        <tr>
                                            <td>
                                                <xsl:value-of select="id"/>
                                            </td>

                                            <td>
                                                <xsl:value-of select="name"/>
                                            </td>

                                            <td>
                                                <xsl:value-of
                                                        select="description"/>
                                            </td>

                                            <td class="duration">
                                                <xsl:value-of
                                                        select="durationMinutes"/>
                                                мин.
                                            </td>

                                            <td>
                                                <a class="button"
                                                   href="/api/routes/{id}/xml">
                                                    Подробнее
                                                </a>

                                                <a class="button button-secondary"
                                                   href="/api/routes/{id}/places/xml">
                                                    Места маршрута
                                                </a>
                                            </td>
                                        </tr>

                                    </xsl:for-each>

                                    <xsl:if test="
                                    count(/List/item | /Route) = 0">
                                        <tr>
                                            <td colspan="5" class="empty">
                                                Маршруты не найдены.
                                            </td>
                                        </tr>
                                    </xsl:if>

                                </tbody>
                            </table>

                        </div>

                    </div>

                </main>

            </body>
        </html>

    </xsl:template>

</xsl:stylesheet>