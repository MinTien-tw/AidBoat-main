import axios from './api';

const API_USER_DONATION_URL = '/user/donation';
const API_ADMIN_DONATION_URL = '/charity/demandDonation';
const API_ADMIN_DISTRIBUTION_URL = '/charity/distribution';
const API_ADMIN_INVENTORY_URL = '/charity/inventory';


export async function getDemand(demandId) {
  try {
    const response = await axios.get(`${API_USER_DONATION_URL}New/findDemandById/${demandId}`);
    return response.data;
  } catch (error) {
    console.error('Error:', error);
    throw error;
  }
}

export async function getAllDemand() {
  try {
    const response = await axios.get(`${API_USER_DONATION_URL}New/allDemand`);
    return response.data;
  } catch (error) {
    console.error('Error:', error);
    throw error;
  }
}

export function addDistribution(formData) {
  try {
    const response = axios.post(`${API_USER_DONATION_URL}/add`, formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    });
    return response.data;
  } catch (error) {
    console.error('Error:', error);
    throw error;
  }
}
// 雨林新增
export async function addDistributionNew(formData) {
  try {
    const response = await axios.post(`/user/donationNew/submitDonation/1`, formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    });
    return response.data;
  } catch (error) {
    console.error('Error:', error);
    throw error;
  }
}

export async function findAllWaitingReview(reviewStatus) {
  try {
    const response = await axios.get(`${API_ADMIN_DONATION_URL}`, {
      params: { reviewStatus }
    });
    return response.data;
  } catch (error) {
    console.error(`Error:`, error);
    throw error;
  }
}

export async function findAllOtherWaitingReview(reviewStatus) {
  try {
    const response = await axios.get(`${API_ADMIN_DONATION_URL}/otherdonation`, {
      params: { reviewStatus }
    });
    return response.data;
  } catch (error) {
    console.error(`Error:`, error);
    throw error;
  }
}

export function updateReview(request) {
  try {
    return axios.put(`${API_ADMIN_DONATION_URL}/review`, request);
  } catch (error) {
    console.error('Error:', error);
    throw error;
  }
}


export async function findAllWaitingDistribution() {
  try {
    const response = await axios.get(`${API_ADMIN_DISTRIBUTION_URL}`);
    return response.data;
  } catch (error) {
    console.error('Error:', error);
    throw error;
  }
}

export async function findInventory(demandId) {
  try {
    const response = await axios.get(`${API_ADMIN_INVENTORY_URL}`, {
      params: { demandId }
    });
    return response.data;
  } catch (error) {
    console.error(`Error:`, error);
    throw error;
  }
}

export async function updateInventory(formData) {
  try {
    const response = await axios.put(
      `${API_ADMIN_INVENTORY_URL}/distribution`,
      formData,
      { headers: { 'Content-Type': 'multipart/form-data' } }
    );
    return response.data;
  } catch (error) {
    console.error('Error:', error);
    throw error;
  }
}

export async function findDonationsByUserAndType() {
  try {
    const response = await axios.get(`${API_USER_DONATION_URL}New/findDonationsByUserAndType/1`)
    return response.data;

  } catch (error) {
    console.error('error find donations by user and type:', error);
    throw error;
  }
}

export async function findDonationsDetailsById(id) {
  try {
    const response = await axios.get(`${API_USER_DONATION_URL}New/findDonationsDetailsById/${id}`)
    return response.data;
  } catch (error) {
    console.error('error', error);
    throw error;
  }
}

export async function deleteDonationsDetailById(id) {
  try {
    const response = await axios.get(`${API_USER_DONATION_URL}New/deleteDonationsDetailById/${id}`)
    return response.data;
  } catch (error) {
    console.error('error', error);
    throw error;
  }
}

export async function updateDonationsDetailById(id, updateData) {
  try {

    const response = await axios.post(`${API_USER_DONATION_URL}New/updateDonationsDetailById/${id}`, updateData, {
      headers: {
        'Content-Type': 'application/form-data'
      }
    });
    return response.data;
  } catch (error) {
    console.error('error', error);
    throw error;
  }
}

export async function findDistributionList(demandId) {
  try {
    const response = await axios.get(`${API_ADMIN_DISTRIBUTION_URL}/list`, {
      params: { demandId }
    });
    return response.data;
  } catch (error) {
    console.error(`Error:`, error);
    throw error;
  }
}

export async function updateAccident(formData) {
  try {
    const response = await axios.put(
      `${API_ADMIN_DISTRIBUTION_URL}/accident`,
      formData,
      { headers: { 'Content-Type': 'multipart/form-data' } }
    );
    return response.data;
  } catch (error) {
    console.error('Error:', error);
    throw error;
  }
}

export async function findAccidentList(demandId) {
  try {
    const response = await axios.get(`${API_ADMIN_DISTRIBUTION_URL}/accident/list`, {
      params: { demandId }
    });
    return response.data;
  } catch (error) {
    console.error(`Error:`, error);
    throw error;
  }
}

export async function findDistribution(distributionItemsId) {
  try {
    const response = await axios.get(`${API_ADMIN_DISTRIBUTION_URL}/list/find`, {
      params: { distributionItemsId }
    });
    return response.data;
  } catch (error) {
    console.error(`Error:`, error);
    throw error;
  }
}

export async function editInventory(formData) {
  try {
    const response = await axios.put(
      `${API_ADMIN_INVENTORY_URL}/distribution/edit`,
      formData,
      { headers: { 'Content-Type': 'multipart/form-data' } }
    );
    return response.data;
  } catch (error) {
    console.error('Error:', error);
    throw error;
  }
}

export async function deleteDistributionItem(distributionItemsId) {
  try {
    const response = await axios.delete(
      `${API_ADMIN_INVENTORY_URL}/distribution/delete`, {
      params: { distributionItemsId }
    });
    return response.data;
  } catch (error) {
    console.error('Error:', error);
    throw error;
  }
}