import { readFileSync } from 'node:fs';
import { expect, test, type Page } from '@playwright/test';

/** Cada prueba cancela las citas que crea, así que se pueden repetir. Los datos son inventados. */
const MEDICO = 'Óscar Pinzón';
const CORREO = 'oscar.pinzon@citas.test';
const DOCUMENTO = '10200300';

function claveInicial(): string {
  if (process.env.MEDICOS_CLAVE_INICIAL) return process.env.MEDICOS_CLAVE_INICIAL;
  const linea = /^MEDICOS_CLAVE_INICIAL=(.+)$/m.exec(readFileSync('../.env', 'utf8'));
  if (!linea?.[1]) throw new Error('Falta MEDICOS_CLAVE_INICIAL en el .env');
  return linea[1].trim();
}

async function abrirSemanaSiguiente(pagina: Page) {
  await pagina.goto('/');
  await pagina.getByRole('button', { name: 'Entrar como invitado' }).click();
  await pagina.getByRole('radio', { name: MEDICO }).check();
  await pagina.getByRole('button', { name: 'Semana siguiente' }).click();
  await pagina.getByRole('group', { name: 'Día' }).getByRole('button', { name: /^miércoles/ }).click();
  await expect(horas(pagina).first()).toBeVisible();
}

const horas = (pagina: Page) => pagina.getByRole('group', { name: 'Hora' }).getByRole('button');

async function elegirPrimeraLibre(pagina: Page): Promise<string> {
  const libre = horas(pagina).filter({ hasText: 'Disponible' }).first();
  const texto = await libre.locator('b').innerText();
  await libre.click();
  return texto;
}

async function llenarPaciente(pagina: Page) {
  await pagina.getByLabel('Nombres').fill('Paciente');
  await pagina.getByLabel('Apellidos').fill('De Prueba');
  await pagina.getByLabel('Documento').fill(DOCUMENTO);
  await pagina.getByLabel('Teléfono').fill('300 000 0000');
  await pagina.getByLabel('Correo').fill('paciente@citas.test');
  await pagina.getByLabel('Edad').fill('34');
  await pagina.getByLabel('Género').selectOption('Femenino');
  await pagina.getByLabel('EPS').fill('EPS De Prueba');
  await pagina.getByLabel('Motivo de consulta').fill('Control de prueba');
}

async function agendar(pagina: Page): Promise<string> {
  const hora = await elegirPrimeraLibre(pagina);
  await llenarPaciente(pagina);
  await pagina.getByRole('button', { name: 'Agendar cita' }).click();
  await expect(pagina.getByRole('dialog', { name: 'Cita agendada' })).toBeVisible();
  await pagina.getByRole('button', { name: 'Listo' }).click();
  return hora;
}

async function cancelarComoInvitado(pagina: Page) {
  await pagina.goto('/invitado/mi-cita');
  await pagina.getByLabel('Documento del paciente').fill(DOCUMENTO);
  await pagina.getByLabel('Teléfono').fill('300 000 0000');
  await pagina.getByRole('button', { name: 'Buscar citas' }).click();
  await pagina.getByRole('button', { name: 'Cancelar cita' }).first().click();
  await pagina.getByRole('button', { name: 'Sí, cancelar' }).click();
  await expect(pagina.getByText('La cita está cancelada')).toBeVisible();
}

test('el invitado agenda, la hora queda ocupada, y al cancelar se libera', async ({ page }) => {
  await abrirSemanaSiguiente(page);
  const hora = await agendar(page);

  await abrirSemanaSiguiente(page);
  const cupo = horas(page).filter({ hasText: hora });
  await expect(cupo).toContainText('Ocupada');
  await expect(cupo).toBeDisabled();

  await cancelarComoInvitado(page);
  await abrirSemanaSiguiente(page);
  await expect(horas(page).filter({ hasText: hora })).toContainText('Disponible');
});

test('si dos personas eligen la misma hora, solo la primera la obtiene', async ({ page, browser }) => {
  const otra = await (await browser.newContext()).newPage();
  await abrirSemanaSiguiente(page);
  await abrirSemanaSiguiente(otra);
  await elegirPrimeraLibre(otra);
  await llenarPaciente(otra);

  const hora = await agendar(page);
  await otra.getByRole('button', { name: 'Agendar cita' }).click();

  await expect(otra.getByRole('alert')).toHaveText('Esa hora ya está ocupada. Elija otra.');
  await otra.getByRole('button', { name: 'Elegir otra hora' }).click();
  await expect(horas(otra).filter({ hasText: hora })).toBeDisabled();
  await cancelarComoInvitado(page);
});

test('los datos inválidos se señalan en su campo', async ({ page }) => {
  await abrirSemanaSiguiente(page);
  await elegirPrimeraLibre(page);
  await llenarPaciente(page);
  await page.getByLabel('Teléfono').fill('12345');
  await page.getByLabel('Nombres').fill('');
  await page.getByRole('button', { name: 'Agendar cita' }).click();

  await expect(page.getByLabel('Teléfono')).toHaveAttribute('aria-invalid', 'true');
  await expect(page.getByText('Escriba los nombres, solo con letras.')).toBeVisible();
});

test('el médico ingresa, ve la cita en su agenda y la cancela', async ({ page }) => {
  await abrirSemanaSiguiente(page);
  const hora = await agendar(page);

  await page.goto('/');
  await page.getByRole('button', { name: 'Soy médico' }).click();
  await page.getByLabel('Correo').fill(CORREO);
  await page.getByLabel('Contraseña').fill('no-es-la-clave');
  await page.getByRole('button', { name: 'Ingresar' }).click();
  await expect(page.getByRole('alert')).toHaveText('El correo o la contraseña no son correctos.');

  await page.getByLabel('Contraseña').fill(claveInicial());
  await page.getByRole('button', { name: 'Ingresar' }).click();
  await expect(page.getByRole('heading', { name: 'Mi agenda' })).toBeVisible();
  await page.getByRole('button', { name: 'Semana siguiente' }).click();
  await page.getByRole('group', { name: 'Día' }).getByRole('button', { name: /^miércoles/ }).click();

  const fila = page.getByRole('row').filter({ hasText: 'Programada' }).filter({ hasText: hora });
  await expect(fila).toContainText('Paciente De Prueba');
  await fila.getByRole('button', { name: /^Ver los datos de/ }).click();
  await expect(page.getByRole('dialog')).toContainText('Control de prueba');
  await page.getByRole('button', { name: 'Observación' }).click();
  await page.getByLabel('Observación', { exact: true }).fill('Trae exámenes de prueba');
  await page.getByRole('button', { name: 'Guardar' }).click();
  await expect(fila).toContainText('Trae exámenes de prueba');
  await fila.getByRole('button', { name: /^Ver los datos de/ }).click();
  await page.getByRole('button', { name: 'Cancelar cita' }).click();
  await page.getByRole('button', { name: 'Sí, cancelar' }).click();
  await expect(fila).toHaveCount(0);

  await page.getByRole('button', { name: 'Cerrar sesión' }).click();
  await page.goto('/medico');
  await expect(page.getByRole('heading', { name: 'Agende su cita médica' })).toBeVisible();
});
