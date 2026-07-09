import json


def lambda_handler(event, context):
    print("[FaaS Audit] Función Serverless de Auditoría iniciada...")

    for record in event.get("Records", []):
        body = record.get("body", "{}")
        try:
            audit = json.loads(body)
            print("=======================================================")
            print("[FaaS Audit] NUEVA AUDITORÍA DE PRODUCTO DETECTADA EN SQS")
            print("=======================================================")
            print(f"Acción Realizada: {audit.get('accion')}")
            print(f"ID Producto: {audit.get('productoId')}")
            print(f"Nombre Producto: {audit.get('nombre')}")
            print(f"Usuario Operador: {audit.get('usuario')}")
            print(f"Fecha Operación: {audit.get('fecha')}")
            print("=======================================================")
        except Exception as error:
            print("Error procesando mensaje de SQS:", str(error))
            print("Mensaje original:", body)
            raise

    return {
        "statusCode": 200,
        "body": json.dumps("Procesamiento de auditoría de TechStore finalizado con éxito.")
    }
